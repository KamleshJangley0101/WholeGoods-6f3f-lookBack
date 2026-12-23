package com.jlg.gateway.wholegoods.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonInclude(Include.NON_EMPTY)
public class ARMachineDTO {

	private String machineName;
	private String specifications;
	private String americasTitle;
	private String worldTitle;
	private String machineType;
	private String inspections;
	private String machineViz;
	private String decals;
	private String machineVizFlow;
	private String imageThumbnail;
	private String handling;
	private String workingCapacity;
	private String workingCapacityCategory;
	private String configuration;
	private String operationalLocation;
	public String getMachineName() {
		return machineName;
	}
	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}
	public String getSpecifications() {
		return specifications;
	}
	public void setSpecifications(String specifications) {
		this.specifications = specifications;
	}
	public String getAmericasTitle() {
		return americasTitle;
	}
	public void setAmericasTitle(String americasTitle) {
		this.americasTitle = americasTitle;
	}
	public String getWorldTitle() {
		return worldTitle;
	}
	public void setWorldTitle(String worldTitle) {
		this.worldTitle = worldTitle;
	}
	public String getMachineType() {
		return machineType;
	}
	public void setMachineType(String machineType) {
		this.machineType = machineType;
	}
	public String getInspections() {
		return inspections;
	}
	public void setInspections(String inspections) {
		this.inspections = inspections;
	}
	public String getMachineViz() {
		return machineViz;
	}
	public void setMachineViz(String machineViz) {
		this.machineViz = machineViz;
	}
	public String getDecals() {
		return decals;
	}
	public void setDecals(String decals) {
		this.decals = decals;
	}
	public String getMachineVizFlow() {
		return machineVizFlow;
	}
	public void setMachineVizFlow(String machineVizFlow) {
		this.machineVizFlow = machineVizFlow;
	}
	public String getImageThumbnail() {
		return imageThumbnail;
	}
	public void setImageThumbnail(String imageThumbnail) {
		this.imageThumbnail = imageThumbnail;
	}
	public String getHandling() {
		return handling;
	}
	public void setHandling(String handling) {
		this.handling = handling;
	}
	public String getWorkingCapacity() {
		return workingCapacity;
	}
	public void setWorkingCapacity(String workingCapacity) {
		this.workingCapacity = workingCapacity;
	}
	public String getWorkingCapacityCategory() {
		return workingCapacityCategory;
	}
	public void setWorkingCapacityCategory(String workingCapacityCategory) {
		this.workingCapacityCategory = workingCapacityCategory;
	}
	public String getConfiguration() {
		return configuration;
	}
	public void setConfiguration(String configuration) {
		this.configuration = configuration;
	}
	public String getOperationalLocation() {
		return operationalLocation;
	}
	public void setOperationalLocation(String operationalLocation) {
		this.operationalLocation = operationalLocation;
	}
	public ARMachineDTO() {
		super();
	}
	public ARMachineDTO(String machineName, String machineType, String imageThumbnail) {
		super();
		this.machineName = machineName;
		this.machineType = machineType;
		this.imageThumbnail = imageThumbnail;
	}
}
