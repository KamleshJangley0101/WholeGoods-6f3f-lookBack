package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * The bulk-load failed and not-processed files: the input machines, in the same shape as the request's
 * "machines" array, so they can be submitted again as they are. Built in Java (not from JSON).
 * <p>
 */
@Getter
@NoArgsConstructor
@JsonPropertyOrder({ "machines" })
public class BulkLoadMachinesFileDTO {

	private List<MachineDTO> machines = new ArrayList<>();

	public BulkLoadMachinesFileDTO(List<MachineDTO> machines) {
		setMachines(machines);
	}

	public void setMachines(List<MachineDTO> machines) {
		this.machines = machines != null ? machines : new ArrayList<>();
	}
}
