package com.jlg.gateway.wholegoods.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_NULL)
public class ErrorCode {
	
	private final String field;
	private final String description;
	
	public ErrorCode(String field, String description) {
		super();
		this.field = field;
		this.description = description;
	}

	public String getField() {
		return field;
	}

	public String getDescription() {
		return description;
	}

	
}
