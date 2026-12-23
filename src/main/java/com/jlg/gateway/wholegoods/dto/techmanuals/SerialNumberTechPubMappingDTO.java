package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

import lombok.Getter;
import lombok.Setter;

/**
 * One row of "mapping": a machine and the publication numbers that apply to it.
 * Used for the oleapis response rows and, as returned, for the bulk-load success file. Only ever filled by Jackson.
 * <p>
 * No field is ever null: a field missing from the JSON keeps its default, and an explicit JSON null becomes ""
 * or an empty list ({@link Nulls#AS_EMPTY}), so the success file never shows null.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "serialNumber", "pvcCode", "modelNumber", "productCode", "techPubs" })
public class SerialNumberTechPubMappingDTO {

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String serialNumber = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String pvcCode = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String modelNumber = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String productCode = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> techPubs = new ArrayList<>();
}
