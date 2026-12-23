package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

public class CostResponseVO implements Serializable{

	private static final long serialVersionUID = 481611259377361206L;
	
	private String opportunityProductId;
	private String aNumber;
	private String standardCost;
	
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
	public String getStandardCost() {
		return standardCost;
	}
	public void setStandardCost(String standardCost) {
		this.standardCost = standardCost;
	}
	
	
}
