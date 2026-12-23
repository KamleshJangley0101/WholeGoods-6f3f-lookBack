package com.jlg.gateway.wholegoods.dto.machineSpec;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MachineSpecResponseDTO {

	@JsonProperty("@odata.context")
	private String oDataContext;
	@JsonProperty("value") 
	private List<MachineSpec> machineSpecs;
	@JsonProperty("@PTC.AppliedContainerContext.LocalTimeZone") 
	private String timezone;
	@JsonProperty("@odata.nextLink") 
	private String nextLink;
	
	public String getoDataContext() {
		return oDataContext;
	}
	public void setoDataContext(String oDataContext) {
		this.oDataContext = oDataContext;
	}
	public List<MachineSpec> getMachineSpecs() {
		return machineSpecs;
	}
	public void setMachineSpecs(List<MachineSpec> machineSpecs) {
		this.machineSpecs = machineSpecs;
	}
	public String getTimezone() {
		return timezone;
	}
	public void setTimezone(String timezone) {
		this.timezone = timezone;
	}
	public String getNextLink() {
		return nextLink;
	}
	public void setNextLink(String nextLink) {
		this.nextLink = nextLink;
	}
	
}
