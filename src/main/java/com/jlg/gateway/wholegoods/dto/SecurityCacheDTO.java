package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class SecurityCacheDTO implements Serializable {

	private static final long serialVersionUID = 4983447165657832256L;
	private String accessKey;
	private long id;

	public String getAccessKey() {
		return accessKey;
	}

	public void setAccessKey(String accessKey) {
		this.accessKey = accessKey;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public SecurityCacheDTO(long id, String accessKey) {
		super();
		this.accessKey = accessKey;
		this.id = id;
	}
}
