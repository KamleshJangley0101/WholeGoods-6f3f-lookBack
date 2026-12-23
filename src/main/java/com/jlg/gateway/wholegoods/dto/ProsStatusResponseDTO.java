package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProsStatusResponseDTO implements Serializable{

	private static final long serialVersionUID = 8469006695187091295L;

	private String state;
    private String originalFileName;
    private SlotDTO slot;
    
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getOriginalFileName() {
		return originalFileName;
	}
	public void setOriginalFileName(String originalFileName) {
		this.originalFileName = originalFileName;
	}
	public SlotDTO getSlot() {
		return slot;
	}
	public void setSlot(SlotDTO slot) {
		this.slot = slot;
	}
    
}
