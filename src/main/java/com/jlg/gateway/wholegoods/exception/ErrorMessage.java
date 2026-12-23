package com.jlg.gateway.wholegoods.exception;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class ErrorMessage {
	
	private int httpStatus;
	private String system;
	private String service;
	@JsonIgnore
	private String eMessage;
	private String developerMessage;
	private List<ErrorCode> errors;
	
	public ErrorMessage(int httpStatus, String system, String service, String eMessage, String developerMessage,
			List<ErrorCode> errors) {
		super();
		this.httpStatus = httpStatus;
		this.system = system;
		this.service = service;
		this.eMessage = eMessage;
		this.developerMessage = developerMessage;
		this.errors = errors;
	}
	
	public int getHttpStatus() {
		return httpStatus;
	}
	public void setHttpStatus(int httpStatus) {
		this.httpStatus = httpStatus;
	}
	public String getSystem() {
		return system;
	}
	public void setSystem(String system) {
		this.system = system;
	}
	public String getService() {
		return service;
	}
	public void setService(String service) {
		this.service = service;
	}
	public List<ErrorCode> getErrors() {
		if(errors == null){
			errors = new ArrayList<ErrorCode>();
		}
		return errors;
	}
	public void setErrors(List<ErrorCode> errors) {
		this.errors = errors;
	}
	public String geteMessage() {
		return eMessage;
	}
	public void seteMessage(String eMessage) {
		this.eMessage = eMessage;
	}
	public String getDeveloperMessage() {
		return developerMessage;
	}
	public void setDeveloperMessage(String developerMessage) {
		this.developerMessage = developerMessage;
	}
	
}
