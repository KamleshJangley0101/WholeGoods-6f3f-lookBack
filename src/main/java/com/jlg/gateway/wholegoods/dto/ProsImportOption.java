package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsImportOption implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String importType;
	private String filename;
	private boolean activateConflictFileGeneration;
	private boolean createWorkspace;
	private String importVersion;
	
	public String getImportType() {
		return importType;
	}
	public void setImportType(String importType) {
		this.importType = importType;
	}
	public String getFilename() {
		return filename;
	}
	public void setFilename(String filename) {
		this.filename = filename;
	}
	public String getImportVersion() {
		return importVersion;
	}
	public void setImportVersion(String importVersion) {
		this.importVersion = importVersion;
	}
	public boolean isActivateConflictFileGeneration() {
		return activateConflictFileGeneration;
	}
	public void setActivateConflictFileGeneration(boolean activateConflictFileGeneration) {
		this.activateConflictFileGeneration = activateConflictFileGeneration;
	}
	public boolean isCreateWorkspace() {
		return createWorkspace;
	}
	public void setCreateWorkspace(boolean createWorkspace) {
		this.createWorkspace = createWorkspace;
	}

}
