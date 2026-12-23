package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

/**
 * Request body of POST /api/v1/tech-manuals/bulk-load. customerNumber, customerType, emailAddress and a non-empty
 * machines list are mandatory (checked upfront: 400). The machines themselves are not validated upfront: a
 * machine missing any of its four fields (or a null entry) goes to the failed file and is not sent to oleapis.
 * The maximum number of machines (techmanuals.bulk-load.max-machines) is checked in the controller.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkLoadRequestDTO {

	@NotEmpty(message = "machines must contain at least one machine")
	private List<MachineDTO> machines;

	/** Recorded in the logs to identify the customer of this one-time load. */
	@NotBlank(message = "customerNumber is required")
	private String customerNumber;

	/** Traditional or Retail (case-insensitive). */
	@NotBlank(message = "customerType is required")
	private String customerType;

	@NotEmpty(message = "emailAddress must contain at least one address")
	private List<@NotBlank(message = "emailAddress must not contain blank entries") @Email(message = "emailAddress contains an invalid address") String> emailAddress;
}
