package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsFileUploadRequestDTO implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String requestId;
	private ProsImportOption importOption;
	private ProsVersionOption versionOption;
	private ProsNotifyOption notifOption;
	
	public String getRequestId() {
		return requestId;
	}
	public void setRequestId(String requestId) {
		this.requestId = requestId;
	}
	public ProsImportOption getImportOption() {
		return importOption;
	}
	public void setImportOption(ProsImportOption importOption) {
		this.importOption = importOption;
	}
	public ProsVersionOption getVersionOption() {
		return versionOption;
	}
	public void setVersionOption(ProsVersionOption versionOption) {
		this.versionOption = versionOption;
	}
	public ProsNotifyOption getNotifOption() {
		return notifOption;
	}
	public void setNotifOption(ProsNotifyOption notifOption) {
		this.notifOption = notifOption;
	}
	
	
	
}
