package com.jlg.gateway.wholegoods.dto;

public class PartsManual {
	
	private String serialNumber;
	private String model;
	private String manual;
	private String brandCode;
	
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	public String getModel() {
		return model;
	}
	public void setModel(String model) {
		this.model = model;
	}
	public String getManual() {
		return manual;
	}
	public void setManual(String manual) {
		this.manual = manual;
	}
	public String getBrandCode() {
		return brandCode;
	}
	public void setBrandCode(String brandCode) {
		this.brandCode = brandCode;
	}
	public PartsManual() {
		super();
	}
	public PartsManual(String serialNumber, String model, String manual, String brandCode) {
		super();
		this.serialNumber = serialNumber;
		this.model = model;
		this.manual = manual;
		this.brandCode = brandCode;
	}
}
