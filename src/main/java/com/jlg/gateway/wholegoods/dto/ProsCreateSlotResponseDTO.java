package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsCreateSlotResponseDTO implements Serializable{

	private static final long serialVersionUID = 7164125212043620162L;

	private String id;
	private String type;
	
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	
}
