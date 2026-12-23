package com.jlg.gateway.wholegoods.dto.picklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SystemLinkResponse {

	@JsonProperty("Response")
	private PicklistResponse partsListResponse;

	public PicklistResponse getPartsListResponse() {
		return partsListResponse;
	}

	public void setPartsListResponse(PicklistResponse partsListResponse) {
		this.partsListResponse = partsListResponse;
	}

}
