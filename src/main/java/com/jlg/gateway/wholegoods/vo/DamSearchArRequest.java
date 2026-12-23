package com.jlg.gateway.wholegoods.vo;

import java.util.List;

public class DamSearchArRequest {
	
	private List<DamSearchArFacetField> facetFields;
	private int count = 1000;

	public List<DamSearchArFacetField> getFacetFields() {
		return facetFields;
	}

	public void setFacetFields(List<DamSearchArFacetField> facetFields) {
		this.facetFields = facetFields;
	}
	public int getCount() {
		return count;
	}

	public void setCount(int count) {
		this.count = count;
	}

	public DamSearchArRequest() {
		super();
	}

	public DamSearchArRequest(List<DamSearchArFacetField> facetFields) {
		super();
		this.facetFields = facetFields;
	}

}
