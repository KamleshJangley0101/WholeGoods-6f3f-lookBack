package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

import jakarta.validation.constraints.NotEmpty;

public class DamSearchRequestVO implements Serializable{						
	private static final long serialVersionUID = -8347325912605758774L;

	@NotEmpty(message = "searchText cannot be empty")
	private String searchText;

	public String getSearchText() {
		return searchText;
	}

	public void setSearchText(String searchText) {
		this.searchText = searchText;
	}

}
