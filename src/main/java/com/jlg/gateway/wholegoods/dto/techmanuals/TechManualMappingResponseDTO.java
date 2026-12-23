package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The bulk-load success file: the mapping rows oleapis returned plus the unique tech
 * publications referenced by those rows.
 * The field order is the order of the all-args constructor's parameters: do not reorder the fields.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({ "mapping", "techPubs" })
public class TechManualMappingResponseDTO {

	private List<SerialNumberTechPubMappingDTO> mapping = new ArrayList<>();
	private List<TechPubDocumentDTO> techPubs = new ArrayList<>();
}
