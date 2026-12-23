package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

public class ANumberLookupResponseVO implements Serializable{
	private static final long serialVersionUID = -1313073862605758774L;

	private String aNumber;
	private String standardCost;
	private String packageName;
	private String packageStandardArray;
	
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
	public String getPackageName() {
		return packageName;
	}
	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}
	public String getPackageStandardArray() {
		return packageStandardArray;
	}
	public void setPackageStandardArray(String packageStandardArray) {
		this.packageStandardArray = packageStandardArray;
	}
	
}
