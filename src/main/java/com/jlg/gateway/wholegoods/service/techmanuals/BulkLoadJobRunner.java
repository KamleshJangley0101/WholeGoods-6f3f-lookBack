package com.jlg.gateway.wholegoods.service.techmanuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.jlg.gateway.wholegoods.configuration.TechManualsProperties;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadJobInfo;
import com.jlg.gateway.wholegoods.dto.techmanuals.MachineDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubRequestDTO;
import com.jlg.gateway.wholegoods.email.BulkLoadResultEmailSender;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient.OleCallException;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient.OleCallResult;
import com.jlg.gateway.wholegoods.util.LogSanitizer;

import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;

/**
 * Runs bulk-load jobs in the background on the techManualsBulkLoadExecutor (one thread per job; jobs may run
 * in parallel, how often the endpoint may be called is limited at APIM). For each job:
 * <ol>
 * <li>puts the machines missing a field straight into the failed file (no oleapis call)</li>
 * <li>calls oleapis for the complete machines one batch at a time, each call tried up to max-attempts times</li>
 * <li>stops early after max-consecutive-failed-calls failed calls in a row, or when the pod is shutting down;
 * the batches not called become NotProcessed</li>
 * <li>always emails the result</li>
 * </ol>
 * Every log line carries the request's jlg-trace-id (copied through the MDC).
 */
@Component
@RequiredArgsConstructor
public class BulkLoadJobRunner {

	private static final Logger LOG = LoggerFactory.getLogger(BulkLoadJobRunner.class);
	private static final int HTTP_BAD_REQUEST = 400;

	private final TechManualsProperties properties;
	private final OracleServiceClient oracleServiceClient;
	private final BulkLoadResultEmailSender emailSender;	
	@Qualifier("techManualsBulkLoadExecutor")
	private final ThreadPoolTaskExecutor executor;

	/** Set when the pod is shutting down: running jobs stop calling oleapis. */
	private final AtomicBoolean shuttingDown = new AtomicBoolean(false);
	/** Jobs running on this pod: thread -> latch released when the job has finished (email sent). */
	private final Map<Thread, CountDownLatch> runningJobs = new ConcurrentHashMap<>();

	/**
	 * Hands the job to a background thread and returns immediately.
	 *
	 * @throws org.springframework.core.task.TaskRejectedException if the executor rejects the job (for example
	 *         after it has been shut down)
	 */
	public void start(List<MachineDTO> machines, List<MachineDTO> invalidMachines, String downstreamCustomerType,
			BulkLoadJobInfo info) {
		executor.execute(() -> run(machines, invalidMachines, downstreamCustomerType, info));
	}

	/**
	 * @param machines        machines with all four fields: sent to oleapis
	 * @param invalidMachines machines missing a field: added to the failed file, never sent to oleapis
	 */
	private void run(List<MachineDTO> machines, List<MachineDTO> invalidMachines, String downstreamCustomerType,
			BulkLoadJobInfo info) {
		CountDownLatch finished = new CountDownLatch(1);
		Thread thread = Thread.currentThread();
		runningJobs.put(thread, finished);

		TechManualsProperties.BulkLoad config = properties.getBulkLoad();
		String prefix = String.format("[TechManuals][BulkLoad][customer=%s][type=%s][traceId=%s]",
				LogSanitizer.sanitize(info.getCustomerNumber()), info.getCustomerType(), info.getTraceId());
		long startMs = System.currentTimeMillis();

		List<List<MachineDTO>> batches = partition(machines, Math.max(1, config.getBatchSize()));
		int totalCalls = batches.size();
		BulkLoadResultAssembler result = new BulkLoadResultAssembler(machines.size() + invalidMachines.size());
		result.addInvalid(invalidMachines);

		String abortReason = null;
		int nextBatch = 0;
		try {
			LOG.info("{} START: totalMachines={}, validMachines={}, invalidMachines={}, totalCalls={}, batchSize={}, emailAddress={}",
					prefix, machines.size() + invalidMachines.size(), machines.size(), invalidMachines.size(), totalCalls,
					config.getBatchSize(), LogSanitizer.sanitize(info.getEmailAddress()));
			int consecutiveFailures = 0;
			while (nextBatch < totalCalls) {
				abortReason = stopReason(consecutiveFailures, config);
				if (abortReason != null) {
					break;
				}
				int call = nextBatch + 1;
				List<MachineDTO> batch = batches.get(nextBatch);
				CallOutcome outcome = callWithRetry(prefix, call, totalCalls, batch, downstreamCustomerType, config,
						result);
				if (outcome == CallOutcome.STOPPED) {
					// Stopped before or between attempts: this batch was not completed, so it is NotProcessed
					abortReason = stopReason(consecutiveFailures, config);
					if (abortReason == null) {
						abortReason = "Job thread interrupted";
					}
					break;
				}
				if (outcome == CallOutcome.SUCCESS) {
					consecutiveFailures = 0;
				} else {
					result.addFailure(batch);
					consecutiveFailures++;
					LOG.warn("{} call {}/{} FAILED after all attempts: {} machines added to the failed file, consecutiveFailedCalls={}",
							prefix, call, totalCalls, batch.size(), consecutiveFailures);
				}
				nextBatch++;
			}
		} catch (Throwable ex) {
			LOG.error("{} Unexpected error: {}", prefix, ex.getMessage(), ex);
			abortReason = "Unexpected error: " + ex.getClass().getSimpleName()
					+ (ex.getMessage() != null ? " - " + ex.getMessage() : "");
		} finally {
			// Clear the interrupt flag (set on shutdown) so the email below can be sent
			boolean interrupted = Thread.interrupted();
			if (nextBatch < totalCalls) {
				List<List<MachineDTO>> remaining = new ArrayList<>(batches.subList(nextBatch, totalCalls));
				result.addNotProcessed(remaining);
				LOG.warn("{} ABORTED: reason='{}', calls not made={}, machines in the not-processed file={}", prefix,
						abortReason, remaining.size(), result.getNotProcessedCount());
			}
			finish(prefix, info, result, totalCalls, abortReason, startMs);
			runningJobs.remove(thread);
			finished.countDown();
			if (interrupted) {
				Thread.currentThread().interrupt();
			}
		}
	}

	// ------------------------------------------------------------------ calls

	private enum CallOutcome {
		SUCCESS, FAILED, STOPPED
	}

	private CallOutcome callWithRetry(String prefix, int call, int totalCalls, List<MachineDTO> batch,
			String downstreamCustomerType, TechManualsProperties.BulkLoad config, BulkLoadResultAssembler result) {
		int maxAttempts = Math.max(1, config.getMaxAttempts());
		OleTechPubRequestDTO request = new OleTechPubRequestDTO(batch, downstreamCustomerType);
		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			if (shouldStop()) {
				return CallOutcome.STOPPED;
			}
			LOG.info("{} call {}/{} attempt {}/{} machines={}", prefix, call, totalCalls, attempt, maxAttempts,
					batch.size());
			long callStart = System.currentTimeMillis();
			int responseCode;
			try {
				OleCallResult response = oracleServiceClient.getTechPubMappings(request, config.getCallTimeoutMs());
				responseCode = response.status();
				LOG.info("{} call {}/{} attempt {}/{} responseCode={} elapsedMs={}", prefix, call, totalCalls, attempt,
						maxAttempts, responseCode, System.currentTimeMillis() - callStart);
				int returned = result.addSuccess(response.body());
				if (returned != batch.size()) {
					LOG.warn("{} call {}/{} rows returned ({}) differ from machines sent ({})", prefix, call,
							totalCalls, returned, batch.size());
				}
				LOG.info("{} call {}/{} PASS: rowsReturned={}", prefix, call, totalCalls, returned);
				return CallOutcome.SUCCESS;
			} catch (OleCallException ex) {
				responseCode = ex.getStatus();
				long elapsedMs = System.currentTimeMillis() - callStart;
				Throwable rootCause = ExceptionUtils.getRootCause(ex);
				String cause = rootCause == null || rootCause == ex ? ""
						: rootCause.getClass().getName() + (rootCause.getMessage() != null ? ": " + rootCause.getMessage() : "");
				boolean lastAttempt = attempt == maxAttempts || responseCode == HTTP_BAD_REQUEST;
				if (lastAttempt && !isInterrupt(ex)) {
					// Last attempt of this call: include the stack trace for troubleshooting
					LOG.warn("{} call {}/{} attempt {}/{} responseCode={} elapsedMs={} error={} rootCause={}", prefix,
							call, totalCalls, attempt, maxAttempts, responseCode == 0 ? "none" : responseCode, elapsedMs,
							ex.getMessage(), cause, ex);
				} else {
					LOG.warn("{} call {}/{} attempt {}/{} responseCode={} elapsedMs={} error={} rootCause={}", prefix,
							call, totalCalls, attempt, maxAttempts, responseCode == 0 ? "none" : responseCode, elapsedMs,
							ex.getMessage(), cause);
				}
				if (isInterrupt(ex)) {
					Thread.currentThread().interrupt();
					return CallOutcome.STOPPED;
				}
			}
			if (responseCode == HTTP_BAD_REQUEST) {
				LOG.warn("{} call {}/{} returned 400: not retried", prefix, call, totalCalls);
				return CallOutcome.FAILED;
			}
			if (attempt < maxAttempts) {
				long waitMs = config.getBackoffMs() * attempt;
				try {
					Thread.sleep(waitMs);
				} catch (InterruptedException ie) {
					Thread.currentThread().interrupt();
					return CallOutcome.STOPPED;
				}
			}
		}
		return CallOutcome.FAILED;
	}

	private boolean shouldStop() {
		return shuttingDown.get() || Thread.currentThread().isInterrupted();
	}

	private String stopReason(int consecutiveFailures, TechManualsProperties.BulkLoad config) {
		if (shuttingDown.get()) {
			return "Pod shutting down";
		}
		if (Thread.currentThread().isInterrupted()) {
			return "Job thread interrupted";
		}
		if (consecutiveFailures >= config.getMaxConsecutiveFailedCalls()) {
			return consecutiveFailures + " consecutive oleapis calls failed";
		}
		return null;
	}

	private static boolean isInterrupt(Throwable ex) {
		for (Throwable t = ex; t != null; t = t.getCause()) {
			if (t instanceof InterruptedException) {
				return true;
			}
		}
		return false;
	}

	// --------------------------------------------------------------- finish

	private void finish(String prefix, BulkLoadJobInfo info, BulkLoadResultAssembler result, int totalCalls,
			String abortReason, long startMs) {
		long elapsedMs = System.currentTimeMillis() - startMs;
		boolean emailSent = false;
		try {
			emailSent = emailSender.sendResults(info, result, totalCalls, abortReason, elapsedMs);
		} catch (RuntimeException ex) {
			LOG.error("{} Result email failed: {}", prefix, ex.getMessage(), ex);
		}
		if (!emailSent) {
			LOG.error("{} Result email was NOT sent to {}", prefix, LogSanitizer.sanitize(info.getEmailAddress()));
		}
		LOG.info("{} END: status={}, partialFailure={}, reason='{}', machinesSubmitted={}, rowsReturned(success)={}, "
				+ "invalid={}, failed={}, notProcessed={}, uniqueTechPubs={}, callsMade={}/{}, callsFailed={}, emailSent={}, "
				+ "elapsedMs={}",
				prefix, abortReason == null ? "COMPLETED" : "ABORTED", result.getFailedCount() > 0,
				StringUtils.defaultString(abortReason), result.getMachinesSubmitted(), result.getRowsReturned(),
				result.getInvalidCount(), result.getDownstreamFailedCount(), result.getNotProcessedCount(),
				result.getUniqueTechPubs(), result.getCallsMade(), totalCalls, result.getCallsFailed(), emailSent,
				elapsedMs);
	}

	// ------------------------------------------------------------- shutdown

	/**
	 * Graceful shutdown: stop every running job and let each email its partial results (ABORTED), waiting up
	 * to shutdown-wait-ms in total. Runs before the executor is destroyed (it is a dependency of this bean).
	 * A job that does not finish in time is lost; only its START log line (with no END) shows it.
	 */
	@PreDestroy
	public void shutdown() {
		shuttingDown.set(true);
		if (runningJobs.isEmpty()) {
			return;
		}
		long waitMs = properties.getBulkLoad().getShutdownWaitMs();
		LOG.warn("[TechManuals][BulkLoad] Pod shutting down: stopping {} running bulk-load job(s) (waiting up to {} ms)",
				runningJobs.size(), waitMs);
		List<CountDownLatch> latches = new ArrayList<>();
		for (Map.Entry<Thread, CountDownLatch> job : runningJobs.entrySet()) {
			job.getKey().interrupt();
			latches.add(job.getValue());
		}
		long deadline = System.currentTimeMillis() + waitMs;
		try {
			for (CountDownLatch latch : latches) {
				long remaining = deadline - System.currentTimeMillis();
				if (remaining <= 0 || !latch.await(remaining, TimeUnit.MILLISECONDS)) {
					LOG.error("[TechManuals][BulkLoad] Not every bulk-load job finished within {} ms of shutdown; "
							+ "unfinished jobs are lost and their results are not emailed", waitMs);
					return;
				}
			}
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	// -------------------------------------------------------------- helpers

	private static List<List<MachineDTO>> partition(List<MachineDTO> machines, int size) {
		List<List<MachineDTO>> batches = new ArrayList<>();
		for (int i = 0; i < machines.size(); i += size) {
			batches.add(new ArrayList<>(machines.subList(i, Math.min(machines.size(), i + size))));
		}
		return batches;
	}
}
