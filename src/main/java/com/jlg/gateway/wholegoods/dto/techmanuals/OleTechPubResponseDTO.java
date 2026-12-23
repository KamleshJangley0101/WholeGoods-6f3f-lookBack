package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import lombok.Getter;
import lombok.Setter;

/**
 * Response body of oleapis POST /api/v1/machines/techPubs. Only ever filled by Jackson.
 * <p>
 * Neither list is ever null: a field missing from the JSON keeps its default, and an explicit JSON null becomes
 * an empty list ({@link Nulls#AS_EMPTY}). BulkLoadResultAssembler loops over both lists without a null check.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class OleTechPubResponseDTO {

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<SerialNumberTechPubMappingDTO> mapping = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<TechPubDocumentDTO> techPubs = new ArrayList<>();
}
