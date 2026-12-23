package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body of oleapis POST /api/v1/machines/techPubs: one batch of machines plus the customer type.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({ "machines", "customerType" })
public class OleTechPubRequestDTO {

	private List<MachineDTO> machines = new ArrayList<>();
	/** "Traditional" or "Retail". */
	private String customerType;
}
