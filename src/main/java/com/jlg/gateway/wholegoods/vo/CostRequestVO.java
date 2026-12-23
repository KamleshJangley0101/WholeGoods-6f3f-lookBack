package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public class CostRequestVO implements Serializable{
	
	private static final long serialVersionUID = -3675596729142257368L;

	@NotEmpty(message = "environment cannot be null")
	@Pattern(regexp = "AA|EE", message = "valid values are AA/ EE")
	private String environment;
	
	@NotEmpty(message = "opportunityProductId cannot be null")
	@Size(max=20, message="opportunityProductId cannot be more than 20 characters")
	private String opportunityProductId;
	
	@NotEmpty(message = "aNumber cannot be null")
	@Size(max=20, message="aNumber cannot be more than 15 characters")
	private String aNumber;

	public String getEnvironment() {
		return environment;
	}

	public void setEnvironment(String environment) {
		this.environment = environment;
	}

	public String getOpportunityProductId() {
		return opportunityProductId;
	}

	public void setOpportunityProductId(String opportunityProductId) {
		this.opportunityProductId = opportunityProductId;
	}

	public String getaNumber() {
		return aNumber;
	}

	public void setaNumber(String aNumber) {
		this.aNumber = aNumber;
	}
	
}
