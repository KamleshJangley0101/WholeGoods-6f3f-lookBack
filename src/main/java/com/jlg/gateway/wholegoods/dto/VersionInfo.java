package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class VersionInfo implements Serializable{

	private static final long serialVersionUID = 4058953112425293942L;

	private String name;
    private boolean working;
     
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public boolean isWorking() {
		return working;
	}
	public void setWorking(boolean working) {
		this.working = working;
	}
     
     
}
