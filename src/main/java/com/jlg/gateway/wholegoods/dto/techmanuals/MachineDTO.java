package com.jlg.gateway.wholegoods.dto.techmanuals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;

/**
 * One machine in the POST /api/v1/tech-manuals/bulk-load request, sent as-is to oleapis.
 * Not validated upfront: a machine is sent to oleapis only when all four fields have a value; otherwise it goes
 * to the failed file.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "serialNumber", "pvcCode", "modelNumber", "productCode" })
public class MachineDTO {

	private String serialNumber;
	private String pvcCode;
	private String modelNumber;
	private String productCode;
}
