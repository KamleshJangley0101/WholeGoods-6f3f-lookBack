package com.jlg.gateway.wholegoods.service.techmanuals;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.jlg.gateway.wholegoods.dto.techmanuals.MachineDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.SerialNumberTechPubMappingDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.TechManualMappingResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.TechPubDocumentDTO;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Collects the result of one bulk-load job, kept as three separate lists (one per result file).
 * <ul>
 * <li>success: the oleapis "mapping" rows of successful calls, as returned</li>
 * <li>failed: the input machines missing a field (never sent to oleapis), then the input machines of calls
 * that failed after all attempts</li>
 * <li>not processed: the input machines of batches never called (or stopped mid-call) because the job
 * aborted</li>
 * </ul>
 * The success techPubs are de-duplicated across all calls by publicationNumber.
 */
@RequiredArgsConstructor
public class BulkLoadResultAssembler {

	private final List<SerialNumberTechPubMappingDTO> successRows = new ArrayList<>();
	@Getter
	private final List<MachineDTO> failedMachines = new ArrayList<>();
	@Getter
	private final List<MachineDTO> notProcessedMachines = new ArrayList<>();
	private final Map<String, TechPubDocumentDTO> techPubs = new LinkedHashMap<>();

	/** The only constructor parameter (the other final fields are initialised here). */
	@Getter
	private final int machinesSubmitted;
	@Getter
	private int callsSucceeded;
	@Getter
	private int callsFailed;
	/** Machines in the failed file because a field was missing (never sent to oleapis). */
	@Getter
	private int invalidCount;
	private int unkeyedTechPubs;

	/**
	 * Adds the rows and tech pubs of a successful call.
	 *
	 * @return number of mapping rows oleapis returned for this call
	 */
	public int addSuccess(OleTechPubResponseDTO body) {
		callsSucceeded++;
		if (body == null) {
			return 0;
		}
		int returned = 0;
		for (SerialNumberTechPubMappingDTO row : body.getMapping()) {
			if (row == null) {
				continue;
			}
			successRows.add(row);
			returned++;
		}

		for (TechPubDocumentDTO doc : body.getTechPubs()) {
			if (doc == null) {
				continue;
			}
			String key = StringUtils.trimToEmpty(doc.getPublicationNumber());
			if (key.isEmpty()) {
				// No publication number to de-duplicate on: keep every such document
				techPubs.put("#unkeyed-" + (++unkeyedTechPubs), doc);
			} else {
				techPubs.putIfAbsent(key, doc);
			}
		}
		return returned;
	}

	/** Adds the input machines missing a field: failed file, never sent to oleapis. */
	public void addInvalid(List<MachineDTO> machines) {
		failedMachines.addAll(machines);
		invalidCount += machines.size();
	}

	/** Adds the input machines of a call that failed after all attempts. */
	public void addFailure(List<MachineDTO> batch) {
		callsFailed++;
		failedMachines.addAll(batch);
	}

	/** Adds the input machines of batches that were never called (or were stopped mid-call). */
	public void addNotProcessed(List<List<MachineDTO>> batches) {
		for (List<MachineDTO> batch : batches) {
			notProcessedMachines.addAll(batch);
		}
	}

	/** The whole success file: every success row plus the unique tech pubs. */
	public TechManualMappingResponseDTO toSuccess() {
		return new TechManualMappingResponseDTO(successRows, new ArrayList<>(techPubs.values()));
	}

	/**
	 * A part of the success file for rows [fromIndex, toIndex): those rows plus only the tech pubs they
	 * reference. Used when the result is too large for one email attachment.
	 */
	public TechManualMappingResponseDTO toSuccessPart(int fromIndex, int toIndex) {
		List<SerialNumberTechPubMappingDTO> partRows = new ArrayList<>(successRows.subList(fromIndex, toIndex));
		Map<String, TechPubDocumentDTO> partTechPubs = new LinkedHashMap<>();
		for (SerialNumberTechPubMappingDTO row : partRows) {
			for (String publicationNumber : row.getTechPubs()) {
				String key = StringUtils.trimToEmpty(publicationNumber);
				TechPubDocumentDTO doc = techPubs.get(key);
				if (doc != null) {
					partTechPubs.putIfAbsent(key, doc);
				}
			}
		}
		return new TechManualMappingResponseDTO(partRows, new ArrayList<>(partTechPubs.values()));
	}

	/** Rows oleapis returned across all successful calls */
	public int getRowsReturned() {
		return successRows.size();
	}

	/** All machines in the failed file: missing a field plus failed oleapis calls. */
	public int getFailedCount() {
		return failedMachines.size();
	}

	/** Machines in the failed file because their oleapis call failed after all attempts. */
	public int getDownstreamFailedCount() {
		return failedMachines.size() - invalidCount;
	}

	public int getNotProcessedCount() {
		return notProcessedMachines.size();
	}

	public int getCallsMade() {
		return callsSucceeded + callsFailed;
	}

	public int getUniqueTechPubs() {
		return techPubs.size();
	}
}
