package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ImportOption implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private boolean activateConflictFileGeneration;
    private boolean createWorkspace;
    private String importType;
    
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
	public String getImportType() {
		return importType;
	}
	public void setImportType(String importType) {
		this.importType = importType;
	}
    
    
}
