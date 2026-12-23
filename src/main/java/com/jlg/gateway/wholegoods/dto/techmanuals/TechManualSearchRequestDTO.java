package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Request body of POST /api/v1/tech-manuals/search. machines must not be empty, no entry may be null, and every
 * machine needs serialNumber, pvcCode, productCode and modelNumber (see {@link TechManualSearchMachineDTO}).
 * The most machines allowed (techmanuals.search.max-machines) is checked in the controller.
 */
public class TechManualSearchRequestDTO {

	@NotEmpty(message = "machines is required")
	private List<@NotNull(message = "Machine is required") @Valid TechManualSearchMachineDTO> machines = new ArrayList<>();

	public List<TechManualSearchMachineDTO> getMachines() {
		return machines;
	}

	public void setMachines(List<TechManualSearchMachineDTO> machines) {
		this.machines = machines;
	}
}
