package com.jlg.gateway.wholegoods.dto.picklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PicklistResponse {

	private boolean hasErrors;

	@JsonProperty("QueryListResponse")
	private QueryListResponse queryListResponse;

	@JsonProperty("FetchNextResponse")
	private QueryListResponse queryListNextResponse;

	private String sessionHandle;
	private String workHandle;

	public boolean isHasErrors() {
		return hasErrors;
	}

	public void setHasErrors(boolean hasErrors) {
		this.hasErrors = hasErrors;
	}

	public QueryListResponse getQueryListResponse() {
		return queryListResponse;
	}

	public void setQueryListResponse(QueryListResponse queryListResponse) {
		this.queryListResponse = queryListResponse;
	}

	public String getSessionHandle() {
		return sessionHandle;
	}

	public void setSessionHandle(String sessionHandle) {
		this.sessionHandle = sessionHandle;
	}

	public String getWorkHandle() {
		return workHandle;
	}

	public void setWorkHandle(String workHandle) {
		this.workHandle = workHandle;
	}

	public QueryListResponse getQueryListNextResponse() {
		return queryListNextResponse;
	}

	public void setQueryListNextResponse(QueryListResponse queryListNextResponse) {
		this.queryListNextResponse = queryListNextResponse;
	}
}
