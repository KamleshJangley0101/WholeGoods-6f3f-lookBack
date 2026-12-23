package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public class PvcLookupRequestVO implements Serializable{

	private static final long serialVersionUID = 1L;

	@NotEmpty(message = "environment cannot be empty")
	@Pattern(regexp = "AA|EE", message = "valid values are AA/ EE")
	private String environment;
	
	@NotEmpty(message = "serialNumber cannot be empty")
	@Size(min=0, max=10, message = "serialNumber max size is 10")
	private String serialNumber;
	
	public String getEnvironment() {
		return environment;
	}
	public void setEnvironment(String environment) {
		this.environment = environment;
	}
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	
}
