package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

public class MachineLookupRequest implements Serializable{

	private static final long serialVersionUID = 1L;

	private String serialNumber;
	private String sessionHandle;

	public MachineLookupRequest(String serialNumber) {
		super();
		this.serialNumber = serialNumber;
	}

	public String getSerialNumber() {
		return serialNumber;
	}

	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}

	public String getSessionHandle() {
		return sessionHandle;
	}

	public void setSessionHandle(String sessionHandle) {
		this.sessionHandle = sessionHandle;
	}

}
