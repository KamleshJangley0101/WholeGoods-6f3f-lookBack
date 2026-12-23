package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class ProsVersionOption implements Serializable {

	private static final long serialVersionUID = 1L;
	
	private String label;
	private Long date;
	private String description;
	
	public String getLabel() {
		return label;
	}
	public void setLabel(String label) {
		this.label = label;
	}
	public Long getDate() {
		return date;
	}
	public void setDate(Long date) {
		this.date = date;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}

}
