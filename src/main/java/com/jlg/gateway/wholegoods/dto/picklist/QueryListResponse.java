package com.jlg.gateway.wholegoods.dto.picklist;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryListResponse {
	private String name;
	private boolean actionSucceeded;
	private boolean moreResults;
	@JsonProperty("DomainEntity")
	private List<DomainEntity> domainEntities;
	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public boolean isActionSucceeded() {
		return actionSucceeded;
	}
	public void setActionSucceeded(boolean actionSucceeded) {
		this.actionSucceeded = actionSucceeded;
	}
	public List<DomainEntity> getDomainEntities() {
		return domainEntities;
	}
	public void setDomainEntities(List<DomainEntity> domainEntities) {
		this.domainEntities = domainEntities;
	}

	public boolean isMoreResults() {
		return moreResults;
	}

	public void setMoreResults(boolean moreResults) {
		this.moreResults = moreResults;
	}
}
