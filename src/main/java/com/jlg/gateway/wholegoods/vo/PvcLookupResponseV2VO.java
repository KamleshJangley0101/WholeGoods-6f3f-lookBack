package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

public class PvcLookupResponseV2VO implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private String pvcNumber;
	private String productCode;
	private String productDescription;
	private String modelNumber;
	private String aItemNumber;
	private String actualShipmentDate;
	private String equipmentType;
	private String equipmentTypeDescription;
	
	public String getPvcNumber() {
		return pvcNumber;
	}
	public void setPvcNumber(String pvcNumber) {
		this.pvcNumber = pvcNumber;
	}
	public String getProductCode() {
		return productCode;
	}
	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}
	public String getProductDescription() {
		return productDescription;
	}
	public void setProductDescription(String productDescription) {
		this.productDescription = productDescription;
	}
	public String getModelNumber() {
		return modelNumber;
	}
	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}
	public String getaItemNumber() {
		return aItemNumber;
	}
	public void setaItemNumber(String aItemNumber) {
		this.aItemNumber = aItemNumber;
	}
	public String getActualShipmentDate() {
		return actualShipmentDate;
	}
	public void setActualShipmentDate(String actualShipmentDate) {
		this.actualShipmentDate = actualShipmentDate;
	}
	public String getEquipmentType() {
		return equipmentType;
	}
	public void setEquipmentType(String equipmentType) {
		this.equipmentType = equipmentType;
	}
	public String getEquipmentTypeDescription() {
		return equipmentTypeDescription;
	}
	public void setEquipmentTypeDescription(String equipmentTypeDescription) {
		this.equipmentTypeDescription = equipmentTypeDescription;
	}
	
}
