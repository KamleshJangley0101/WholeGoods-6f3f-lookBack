package com.jlg.gateway.wholegoods.dto.picklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IonPicklistResponseDTO {

	@JsonProperty("System-Link")
	private SystemLinkResponse systemLinkResponse;

	public SystemLinkResponse getSystemLinkResponse() {
		return systemLinkResponse;
	}

	public void setSystemLinkResponse(SystemLinkResponse systemLinkResponse) {
		this.systemLinkResponse = systemLinkResponse;
	}
	
}
