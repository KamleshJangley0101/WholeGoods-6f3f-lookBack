package com.jlg.gateway.wholegoods.email;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.gateway.wholegoods.configuration.TechManualsProperties;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadJobInfo;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadMachinesFileDTO;
import com.jlg.gateway.wholegoods.service.techmanuals.BulkLoadResultAssembler;
import com.jlg.gateway.wholegoods.util.LogSanitizer;

import lombok.RequiredArgsConstructor;

/**
 * Emails for POST /api/v1/tech-manuals/bulk-load
 * <ul>
 * <li>result email(s): to the request's emailAddress list, copied (CC) to the tech manuals admins. One zip holding the result files:
 * <ul>
 * <li>&lt;base&gt;-success.json: the mapping rows oleapis returned plus their tech pubs</li>
 * <li>&lt;base&gt;-failed.json: input machines whose call failed after all attempts (only when there are any)</li>
 * <li>&lt;base&gt;-not-processed.json: input machines not processed because the job aborted (only when there
 * are any)</li>
 * </ul>
 * When the zip is larger than techmanuals.bulk-load.max-attachment-bytes, the success file is split across
 * several emails; the failed and not-processed files are always in part 1.</li>
 * <li>summary email: to the tech manuals admins only, with every count and the abort reason.</li>
 * </ul>
 * Sending never throws; failures are logged and retried once.
 */
@Component
@RequiredArgsConstructor
public class BulkLoadResultEmailSender {

	private static final Logger LOG = LoggerFactory.getLogger(BulkLoadResultEmailSender.class);
	private static final int MAX_SPLIT_ROUNDS = 8;
	private static final int SEND_ATTEMPTS = 2;
	private static final String NL = "\r\n";

	private final TechManualsProperties properties;
	/** Lombok copies this {@code @Qualifier} onto the generated constructor's parameter (see lombok.config). */
	@Qualifier("emailUtilCore")
	private final EmailUtilCore emailUtilCore;
	/** Initialised here, so it is not a constructor parameter. */
	private final ObjectMapper jsonMapper = new ObjectMapper().configure(JsonGenerator.Feature.AUTO_CLOSE_TARGET,
			false);

	/** One JSON file inside a result zip. */
	private record ZipItem(String name, Object content) {
	}

	/** One result zip (one email) and the names of the files inside it. */
	private record ResultZip(byte[] bytes, List<String> entryNames) {
	}

	// ------------------------------------------------------------------ results

	/**
	 * Emails the result files to the job's emailAddress list (CC the admins), then the summary to the admins.
	 *
	 * @param abortReason null when the job completed, otherwise why it stopped early
	 * @return true when every result email (all parts) was sent
	 */
	public boolean sendResults(BulkLoadJobInfo info, BulkLoadResultAssembler result, int totalCalls,
			String abortReason, long elapsedMs) {
		String status = abortReason == null ? "COMPLETED" : "ABORTED";
		String baseName = "bulk-load-" + safeFileName(info.getCustomerNumber()) + "-" + info.getTraceId();
		String subjectBase = "Tech Manuals Bulk Load " + status + " - customer " + info.getCustomerNumber() + " - "
				+ info.getTraceId();
		String to = String.join(",", info.getEmailAddress());
		String admins = adminEmails();
		long maxBytes = properties.getBulkLoad().getMaxAttachmentBytes();

		List<ResultZip> zips;
		try {
			zips = buildZips(result, baseName, maxBytes);
		} catch (IOException | RuntimeException ex) {
			LOG.error("[TechManuals][BulkLoad] Could not build the result zip: {}", ex.getMessage(), ex);
			String body = "The tech manual results for customer " + info.getCustomerNumber()
					+ " could not be created." + NL + NL + "Please contact support and quote trace id "
					+ info.getTraceId() + "." + NL;
			boolean sent = sendWithRetry(to, admins, subjectBase, body, null, null, info.getTraceId());
			sendAdminSummary(info, result, totalCalls, abortReason, elapsedMs, admins, to, List.of(), sent,
					"The result file could not be created: " + ex.getMessage());
			return sent;
		}

		int parts = zips.size();
		LOG.info("[TechManuals][BulkLoad] Result zip ready: parts={}, sizes(bytes)={}", parts,
				zips.stream().map(z -> String.valueOf(z.bytes().length)).collect(Collectors.toList()));

		List<String> attachmentNames = new ArrayList<>();
		boolean allSent = true;
		for (int i = 0; i < parts; i++) {
			int part = i + 1;
			ResultZip zip = zips.get(i);
			String subject = parts > 1 ? subjectBase + " (part " + part + " of " + parts + ")" : subjectBase;
			String fileName = parts > 1 ? baseName + "-part" + part + "of" + parts + ".zip" : baseName + ".zip";
			attachmentNames.add(fileName + " (" + zip.bytes().length + " bytes): " + String.join(", ", zip.entryNames()));
			String body = requesterText(info, result, abortReason, zip.entryNames(), baseName, part, parts);
			boolean sent = sendWithRetry(to, admins, subject, body, zip.bytes(), fileName, info.getTraceId());
			allSent &= sent;
		}

		sendAdminSummary(info, result, totalCalls, abortReason, elapsedMs, admins, to, attachmentNames, allSent, null);
		return allSent;
	}

	// --------------------------------------------------------------------- zips

	/**
	 * One zip with every file when it fits. Otherwise the success rows are split into parts (each with only the
	 * techPubs its rows reference), doubling the number of parts until every zip fits; the failed and
	 * not-processed files go in part 1. Files with no machines are left out.
	 */
	private List<ResultZip> buildZips(BulkLoadResultAssembler result, String baseName, long maxBytes)
			throws IOException {
		List<ZipItem> firstPartFiles = new ArrayList<>();
		if (result.getFailedCount() > 0) {
			firstPartFiles.add(new ZipItem(baseName + "-failed.json",
					new BulkLoadMachinesFileDTO(result.getFailedMachines())));
		}
		if (result.getNotProcessedCount() > 0) {
			firstPartFiles.add(new ZipItem(baseName + "-not-processed.json",
					new BulkLoadMachinesFileDTO(result.getNotProcessedMachines())));
		}

		if (!firstPartFiles.isEmpty()) {
			ResultZip firstPartOnly = zip(firstPartFiles);
			if (firstPartOnly.bytes().length > maxBytes && result.getRowsReturned() > 0) {
				// Practically impossible (these files hold only the 4 input fields per machine): keep them in a
				// zip of their own so the success file can still be split to size
				LOG.warn("[TechManuals][BulkLoad] Failed/not-processed files alone are {} bytes (limit {}): sent in their own email",
						firstPartOnly.bytes().length, maxBytes);
				List<ResultZip> zips = new ArrayList<>();
				zips.add(firstPartOnly);
				zips.addAll(splitSuccess(result, baseName, maxBytes, List.of()));
				return zips;
			}
		}
		return splitSuccess(result, baseName, maxBytes, firstPartFiles);
	}

	private List<ResultZip> splitSuccess(BulkLoadResultAssembler result, String baseName, long maxBytes,
			List<ZipItem> firstPartFiles) throws IOException {
		int rowCount = result.getRowsReturned();
		if (rowCount == 0) {
			// Nothing succeeded: no success file
			return List.of(zip(firstPartFiles));
		}
		List<ZipItem> wholeFiles = new ArrayList<>();
		wholeFiles.add(new ZipItem(baseName + "-success.json", result.toSuccess()));
		wholeFiles.addAll(firstPartFiles);
		ResultZip whole = zip(wholeFiles);
		if (whole.bytes().length <= maxBytes || rowCount <= 1) {
			return List.of(whole);
		}

		int parts = (int) Math.min(rowCount, Math.max(2, (whole.bytes().length / maxBytes) + 1));
		for (int round = 0; round < MAX_SPLIT_ROUNDS; round++) {
			List<ResultZip> zips = new ArrayList<>();
			int chunk = (int) Math.ceil((double) rowCount / parts);
			int actualParts = (int) Math.ceil((double) rowCount / chunk);
			boolean fits = true;
			for (int p = 0; p < actualParts; p++) {
				int from = p * chunk;
				int to = Math.min(rowCount, from + chunk);
				List<ZipItem> files = new ArrayList<>();
				files.add(new ZipItem(baseName + "-success-part" + (p + 1) + "of" + actualParts + ".json",
						result.toSuccessPart(from, to)));
				if (p == 0) {
					files.addAll(firstPartFiles);
				}
				ResultZip zip = zip(files);
				if (zip.bytes().length > maxBytes && chunk > 1) {
					fits = false;
					break;
				}
				zips.add(zip);
			}
			if (fits) {
				return zips;
			}
			parts = Math.min(rowCount, parts * 2);
		}
		throw new IOException("Result could not be split into attachments of at most " + maxBytes + " bytes");
	}

	private ResultZip zip(List<ZipItem> files) throws IOException {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		List<String> names = new ArrayList<>();
		try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
			for (ZipItem file : files) {
				zip.putNextEntry(new ZipEntry(file.name()));
				jsonMapper.writeValue(zip, file.content());
				zip.closeEntry();
				names.add(file.name());
			}
		}
		return new ResultZip(bytes.toByteArray(), names);
	}

	// -------------------------------------------------------------- email text

	/** Result email body for the requesters: no summary counts and no abort reason. */
	private String requesterText(BulkLoadJobInfo info, BulkLoadResultAssembler result, String abortReason,
			List<String> entryNames, String baseName, int part, int parts) {
		StringBuilder text = new StringBuilder();
		text.append("Attached are the tech manual results for customer ").append(info.getCustomerNumber())
				.append('.').append(NL);
		if (parts > 1) {
			text.append("The result is too large for one email and is split into ").append(parts)
					.append(" emails. This is part ").append(part).append(" of ").append(parts).append('.').append(NL);
		}
		if (abortReason != null) {
			text.append("The bulk load stopped before every machine was processed.").append(NL);
		}
		List<String> retryFiles = new ArrayList<>();
		if (result.getFailedCount() > 0) {
			retryFiles.add(baseName + "-failed.json");
		}
		if (result.getNotProcessedCount() > 0) {
			retryFiles.add(baseName + "-not-processed.json");
		}
		if (!retryFiles.isEmpty()) {
			text.append("Some machines could not be processed. They are listed in ")
					.append(String.join(" and ", retryFiles)).append(parts > 1 ? " (in part 1)" : "").append('.')
					.append(NL);
			boolean otherFailures = result.getDownstreamFailedCount() > 0 || result.getNotProcessedCount() > 0;
			if (result.getInvalidCount() > 0) {
				text.append("Machines with an empty serialNumber, pvcCode, modelNumber or productCode must have all four "
						+ "fields filled in before they are submitted again.").append(NL);
				if (otherFailures) {
					text.append("The other machines in these files can be submitted again as they are.").append(NL);
				}
			} else {
				text.append("They can be submitted again as they are.").append(NL);
			}
		}
		text.append(NL).append("Files in this attachment:").append(NL);
		for (String name : entryNames) {
			text.append("- ").append(name).append(": ").append(describe(name)).append(NL);
		}
		text.append(NL).append("Trace id (quote it to support): ").append(info.getTraceId()).append(NL);
		return text.toString();
	}

	private static String describe(String entryName) {
		if (entryName.endsWith("-failed.json")) {
			return "machines that could not be processed";
		}
		if (entryName.endsWith("-not-processed.json")) {
			return "machines that were not processed";
		}
		return "machines and their tech manuals";
	}

	/** Summary for the tech manuals admins: every count, the abort reason and what was sent. */
	private void sendAdminSummary(BulkLoadJobInfo info, BulkLoadResultAssembler result, int totalCalls,
			String abortReason, long elapsedMs, String admins, String requesters, List<String> attachments,
			boolean resultEmailsSent, String fileError) {
		if (admins.isEmpty()) {
			LOG.warn("[TechManuals][BulkLoad] techmanuals.bulk-load.admin-emails is empty: summary email not sent (traceId={})",
					info.getTraceId());
			return;
		}
		boolean someFailed = result.getFailedCount() > 0;
		String status = abortReason != null ? "ABORTED" : someFailed ? "COMPLETED (some machines failed)" : "COMPLETED";

		StringBuilder text = new StringBuilder();
		text.append("Tech manuals bulk load summary.").append(NL).append(NL);
		line(text, "Status", status);
		if (abortReason != null) {
			line(text, "Reason", abortReason);
		}
		if (result.getInvalidCount() > 0) {
			text.append("Some machines were missing a field: they are in the failed file.")
					.append(NL);
		}
		if (result.getDownstreamFailedCount() > 0) {
			text.append("Some oleapis calls failed after all attempts: their machines are in the failed file.").append(NL);
		}
		text.append(NL);
		line(text, "Trace id", info.getTraceId());
		line(text, "Customer number", info.getCustomerNumber());
		line(text, "Customer type", info.getCustomerType());
		line(text, "Requested by", requesters);
		line(text, "Started at (UTC)", info.getStartedAt());
		line(text, "Elapsed", formatElapsed(elapsedMs));
		text.append(NL);
		line(text, "Machines submitted", String.valueOf(result.getMachinesSubmitted()));
		line(text, "Rows returned by oleapis (success file)", String.valueOf(result.getRowsReturned()));
		line(text, "Machines with missing fields (failed file, not sent to oleapis)",
				String.valueOf(result.getInvalidCount()));
		line(text, "Machines whose oleapis call failed (failed file)", String.valueOf(result.getDownstreamFailedCount()));
		line(text, "Machines not processed (not-processed file)", String.valueOf(result.getNotProcessedCount()));
		line(text, "Unique tech pubs", String.valueOf(result.getUniqueTechPubs()));
		text.append(NL);
		line(text, "Calls made / total calls", result.getCallsMade() + " / " + totalCalls);
		line(text, "Calls failed", String.valueOf(result.getCallsFailed()));
		text.append(NL);
		if (fileError != null) {
			line(text, "Result file", fileError);
		} else {
			line(text, "Result emails", attachments.size() + " (copied to the admins)");
			for (String attachment : attachments) {
				text.append("- ").append(attachment).append(NL);
			}
		}
		line(text, "Result emails sent", resultEmailsSent ? "yes" : "NO, see the logs");

		String subject = "Tech Manuals Bulk Load summary - " + (abortReason == null ? "COMPLETED" : "ABORTED")
				+ " - customer " + info.getCustomerNumber() + " - " + info.getTraceId();
		sendWithRetry(admins, null, subject, text.toString(), null, null, info.getTraceId());
	}

	// ------------------------------------------------------------- gateway-core

	/**
	 * Sends through gateway-core, with or without one attachment; one retry on failure. gateway-core sends an
	 */
	private boolean sendWithRetry(String to, String cc, String subject, String body, byte[] attachment,
			String fileName, String traceId) {
		for (int attempt = 1; attempt <= SEND_ATTEMPTS; attempt++) {
			boolean sent;
			try {
				sent = attachment != null
						? emailUtilCore.sendMailWithAttachmentByteArray(to, cc, subject, body, attachment, fileName)
						: emailUtilCore.sendMailWithResult(to, subject, textAsHtml(body));
			} catch (RuntimeException ex) {
				LOG.error("[TechManuals][BulkLoad] Email failed: traceId={}, subject='{}', error={}", traceId,
						LogSanitizer.sanitize(subject), ex.getMessage());
				sent = false;
			}
			if (sent) {
				LOG.info("[TechManuals][BulkLoad] Email sent: subject='{}', attempt={}", LogSanitizer.sanitize(subject),
						attempt);
				return true;
			}
			LOG.error("[TechManuals][BulkLoad] Email not sent: traceId={}, subject='{}', attempt={}/{}", traceId,
					LogSanitizer.sanitize(subject), attempt, SEND_ATTEMPTS);
		}
		return false;
	}

	// ----------------------------------------------------------------- helpers

	private String adminEmails() {
		return StringUtils.trimToEmpty(properties.getBulkLoad().getAdminEmails());
	}

	private static String textAsHtml(String text) {
		return HtmlUtils.htmlEscape(text).replace(NL, "<br>");
	}

	private static void line(StringBuilder text, String label, String value) {
		text.append(label).append(": ").append(StringUtils.defaultString(value)).append(NL);
	}

	private static String safeFileName(String value) {
		String safe = StringUtils.defaultString(value).replaceAll("[^A-Za-z0-9_-]", "_");
		return safe.isEmpty() ? "customer" : safe;
	}

	private static String formatElapsed(long elapsedMs) {
		Duration d = Duration.ofMillis(elapsedMs);
		return String.format("%dh %02dm %02ds", d.toHours(), d.toMinutesPart(), d.toSecondsPart());
	}
}
