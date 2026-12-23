package com.jlg.gateway.wholegoods.exception;

public class TimeoutException extends GeneralException{
	
	private static final long serialVersionUID = 2743161075764488058L;

	public TimeoutException(ErrorMessage errorMessage) {
		super(errorMessage);
	}
	
	public TimeoutException(ErrorMessage errorMessage, String message) {
		super(errorMessage, message);
	}

}
