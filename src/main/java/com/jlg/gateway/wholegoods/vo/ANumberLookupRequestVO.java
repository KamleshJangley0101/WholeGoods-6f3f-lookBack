package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;


public class ANumberLookupRequestVO implements Serializable{
	private static final long serialVersionUID = -1313073862605758774L;

	@NotEmpty(message = "environment cannot be empty")
	@Pattern(regexp = "AA|EE", message = "valid values are AA/ EE")
	private String environment;
	
	@NotEmpty(message = "productCode cannot be empty")
	private String productCode;
	
	@NotEmpty(message = "configCode cannot be empty")
	private String configCode;
	
	private String paintGroupCode;
	
	public String getEnvironment() {
		return environment;
	}
	public void setEnvironment(String environment) {
		this.environment = environment;
	}
	public String getProductCode() {
		return productCode;
	}
	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}
	public String getConfigCode() {
		return configCode;
	}
	public void setConfigCode(String configCode) {
		this.configCode = configCode;
	}
	public String getPaintGroupCode() {
		return paintGroupCode;
	}
	public void setPaintGroupCode(String paintGroupCode) {
		this.paintGroupCode = paintGroupCode;
	}
	
}
