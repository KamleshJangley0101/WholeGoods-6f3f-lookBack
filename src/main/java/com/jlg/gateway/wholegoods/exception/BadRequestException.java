package com.jlg.gateway.wholegoods.exception;

public class BadRequestException extends GeneralException{
	
	private static final long serialVersionUID = -4136298241615181901L;

	public BadRequestException(ErrorMessage errorMessage) {
		super(errorMessage);
	}
	
	public BadRequestException(ErrorMessage errorMessage, String message) {
		super(errorMessage, message);
	}

}
