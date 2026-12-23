package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsFileLaunchRequestDTO implements Serializable{

	private static final long serialVersionUID = 1L;

	private VersionInfo  versionInfo;
	private ImportOption importOption;
	
	public VersionInfo getVersionInfo() {
		return versionInfo;
	}
	public void setVersionInfo(VersionInfo versionInfo) {
		this.versionInfo = versionInfo;
	}
	public ImportOption getImportOption() {
		return importOption;
	}
	public void setImportOption(ImportOption importOption) {
		this.importOption = importOption;
	}
	
	
}
