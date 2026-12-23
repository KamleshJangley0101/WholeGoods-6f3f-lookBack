package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.Setter;

/**
 * One manual in the GET /api/v1/tech-manuals/updated response.
 *
 */
@Getter
@Setter
@JsonPropertyOrder({ "documentName", "documentType", "publicationNumber", "releaseDate", "modifiedDate",
		"isNew", "isUpdated", "isMetaUpdated", "serialNumberRange", "serialNumberExcluded", "specialSerialNumber",
		"pvcCode", "productCode", "modelNumber", "manualCode", "revision", "language", "url" })
public class UpdatedTechManualDTO {

	private String documentName = "";
	private List<String> documentType = new ArrayList<>();
	private String publicationNumber = "";
	private String releaseDate = "";
	private String modifiedDate = "";
	private boolean isNew;
	private boolean isUpdated;
	private boolean isMetaUpdated;
	private String serialNumberRange = "";
	private String serialNumberExcluded = "";
	private String specialSerialNumber = "";
	private List<String> pvcCode = new ArrayList<>();
	private List<String> productCode = new ArrayList<>();
	private List<String> modelNumber = new ArrayList<>();
	private List<String> manualCode = new ArrayList<>();
	private String revision = "";
	private String language = "";
	private String url = "";

	/*
	 * The three boolean flags keep hand-written accessors (Lombok skips methods that already exist): the getters
	 * need @JsonProperty so the JSON keys stay "isNew" / "isUpdated" / "isMetaUpdated" rather than "new" / ...
	 */

	@JsonProperty("isNew")
	public boolean isNew() {
		return isNew;
	}

	public void setNew(boolean isNew) {
		this.isNew = isNew;
	}

	@JsonProperty("isUpdated")
	public boolean isUpdated() {
		return isUpdated;
	}

	public void setUpdated(boolean isUpdated) {
		this.isUpdated = isUpdated;
	}

	@JsonProperty("isMetaUpdated")
	public boolean isMetaUpdated() {
		return isMetaUpdated;
	}

	public void setMetaUpdated(boolean isMetaUpdated) {
		this.isMetaUpdated = isMetaUpdated;
	}
}
