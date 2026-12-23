package com.jlg.gateway.wholegoods.exception;

public class ServiceException extends GeneralException{
	

	private static final long serialVersionUID = 7625260315475176248L;

	public ServiceException(ErrorMessage errorMessage) {
		super(errorMessage);
	}
	
	public ServiceException(ErrorMessage errorMessage, String message) {
		super(errorMessage, message);
	}

}
