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
 * One tech publication in the bulk-load result, taken as returned by oleapis. Only ever filled by Jackson.
 * <p>
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "documentName", "documentType", "publicationNumber", "releaseDate", "modifiedDate",
		"pvcCode", "productCode", "modelNumber", "serialNumberRange", "serialNumberExcluded", "specialSerialNumber",
		"manualCode", "revision", "language", "url" })
public class TechPubDocumentDTO {

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String documentName = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> documentType = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String publicationNumber = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String releaseDate = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String modifiedDate = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> pvcCode = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> productCode = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> modelNumber = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String serialNumberRange = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String serialNumberExcluded = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String specialSerialNumber = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private List<String> manualCode = new ArrayList<>();

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String revision = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String language = "";

	@JsonSetter(nulls = Nulls.AS_EMPTY)
	private String url = "";
}
