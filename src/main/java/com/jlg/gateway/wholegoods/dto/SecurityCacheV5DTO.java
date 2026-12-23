package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

public class SecurityCacheV5DTO implements Serializable {

	private static final long serialVersionUID = -5354709508332936770L;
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

	public SecurityCacheV5DTO(long id, String accessKey) {
		super();
		this.accessKey = accessKey;
		this.id = id;
	}
}
