package com.jlg.gateway.wholegoods.exception;

public class GeneralException extends RuntimeException{

	private static final long serialVersionUID = 4850164682372523454L;
	private ErrorMessage errorMessage;
	private String message;

	public GeneralException() {
	}
	
	public GeneralException(ErrorMessage errorMessage) {
		super();
		this.errorMessage = errorMessage;
	}


	public GeneralException(ErrorMessage errorMessage, String message) {
		super(message);
		this.errorMessage = errorMessage;
		this.message = message;
	}

	public ErrorMessage getErrorMessage() {
		return errorMessage;
	}

	public void setErrorMessage(ErrorMessage errorMessage) {
		this.errorMessage = errorMessage;
	}

	public String getMessage() {
		return this.message;
	}

	public void setMessage(String message) {
		this.message = message;
	}
}
