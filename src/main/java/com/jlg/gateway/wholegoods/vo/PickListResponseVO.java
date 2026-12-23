package com.jlg.gateway.wholegoods.vo;

import java.util.List;
import java.util.Map;

public class PickListResponseVO {

	private String sessionHandle;
	private String workHandle;
	private boolean hasMoreResults;

	private List<Map<String, String>> parts;

	public List<Map<String, String>> getParts() {
		return parts;
	}

	public void setParts(List<Map<String, String>> parts) {
		this.parts = parts;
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

	public boolean isHasMoreResults() {
		return hasMoreResults;
	}

	public void setHasMoreResults(boolean hasMoreResults) {
		this.hasMoreResults = hasMoreResults;
	}
}
