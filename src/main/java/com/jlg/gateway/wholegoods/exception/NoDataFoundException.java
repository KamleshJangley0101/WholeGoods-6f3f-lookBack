package com.jlg.gateway.wholegoods.exception;

public class NoDataFoundException extends GeneralException{
	
	private static final long serialVersionUID = 4568911229156251377L;

	public NoDataFoundException(ErrorMessage errorMessage) {
		super(errorMessage);
	}
	
	public NoDataFoundException(ErrorMessage errorMessage, String message) {
		super(errorMessage, message);
	}


}
