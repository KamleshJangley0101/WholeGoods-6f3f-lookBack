package com.jlg.gateway.wholegoods.exception;

public class AuthenticationException extends GeneralException{

	private static final long serialVersionUID = -958359981454866094L;

	public AuthenticationException(ErrorMessage errorMessage) {
		super(errorMessage);
	}
	
	public AuthenticationException(ErrorMessage errorMessage, String message) {
		super(errorMessage, message);
	}
}
