package com.jlg.gateway.wholegoods.dto.techmanuals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * One machine in the POST /api/v1/tech-manuals/search request. All four fields are required (validated by
 * annotation). Kept separate from {@link MachineDTO} on purpose: bulk-load must not validate its machines upfront.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class TechManualSearchMachineDTO {

	@NotBlank(message = "Required")
	private String serialNumber;

	@NotBlank(message = "Required")
	private String pvcCode;

	@NotBlank(message = "Required")
	private String productCode;

	@NotBlank(message = "Required")
	private String modelNumber;

	/** The machine as sent to oleapis (fields as received, not trimmed). */
	public MachineDTO toMachineDTO() {
		MachineDTO machine = new MachineDTO();
		machine.setSerialNumber(serialNumber);
		machine.setPvcCode(pvcCode);
		machine.setProductCode(productCode);
		machine.setModelNumber(modelNumber);
		return machine;
	}
}
