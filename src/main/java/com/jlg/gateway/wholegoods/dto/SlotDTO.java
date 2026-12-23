package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class SlotDTO implements Serializable{

	private static final long serialVersionUID = 1L;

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
