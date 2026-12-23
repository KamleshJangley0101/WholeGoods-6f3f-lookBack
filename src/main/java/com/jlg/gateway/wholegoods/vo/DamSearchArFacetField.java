package com.jlg.gateway.wholegoods.vo;

public class DamSearchArFacetField {
	
	private String searchKey;
	private String operation = "Or";
	private String sortType = "count";
	private String sortOption = "ascending";
	private String[] values;
	private String[] excluded;
	public String getSearchKey() {
		return searchKey;
	}
	public void setSearchKey(String searchKey) {
		this.searchKey = searchKey;
	}
	public String getOperation() {
		return operation;
	}
	public void setOperation(String operation) {
		this.operation = operation;
	}
	public String getSortType() {
		return sortType;
	}
	public void setSortType(String sortType) {
		this.sortType = sortType;
	}
	public String getSortOption() {
		return sortOption;
	}
	public void setSortOption(String sortOption) {
		this.sortOption = sortOption;
	}
	public String[] getValues() {
		return values;
	}
	public void setValues(String[] values) {
		this.values = values;
	}
	public String[] getExcluded() {
		return excluded;
	}
	public void setExcluded(String[] excluded) {
		this.excluded = excluded;
	}
	public DamSearchArFacetField() {
		super();
	}
	public DamSearchArFacetField(String searchKey, String operation, String sortType, String sortOption,
			String[] values, String[] excluded) {
		super();
		this.searchKey = searchKey;
		this.operation = operation;
		this.sortType = sortType;
		this.sortOption = sortOption;
		this.values = values;
		this.excluded = excluded;
	}
}
