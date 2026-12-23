package com.jlg.gateway.wholegoods.dto.machineSpec;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MachineSpecClassification {

	@JsonProperty("ClfNodeInternalName") String clfNodeInternalName;
	@JsonProperty("ClfNodeDisplayName") String clfNodeDisplayName;
	@JsonProperty("ClfNodeHierarchyDisplayName") String clfNodeHierarchyDisplayName;
	@JsonProperty("ClassificationAttributes") List<ClassificationAttributes> classificationAttributes;
	
	public String getClfNodeInternalName() {
		return clfNodeInternalName;
	}
	public void setClfNodeInternalName(String clfNodeInternalName) {
		this.clfNodeInternalName = clfNodeInternalName;
	}
	public String getClfNodeDisplayName() {
		return clfNodeDisplayName;
	}
	public void setClfNodeDisplayName(String clfNodeDisplayName) {
		this.clfNodeDisplayName = clfNodeDisplayName;
	}
	public String getClfNodeHierarchyDisplayName() {
		return clfNodeHierarchyDisplayName;
	}
	public void setClfNodeHierarchyDisplayName(String clfNodeHierarchyDisplayName) {
		this.clfNodeHierarchyDisplayName = clfNodeHierarchyDisplayName;
	}
	public List<ClassificationAttributes> getClassificationAttributes() {
		return classificationAttributes;
	}
	public void setClassificationAttributes(List<ClassificationAttributes> classificationAttributes) {
		this.classificationAttributes = classificationAttributes;
	}
	
	
}
