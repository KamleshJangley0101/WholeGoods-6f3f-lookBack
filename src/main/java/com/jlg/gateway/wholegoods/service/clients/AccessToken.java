package com.jlg.gateway.wholegoods.service.clients;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AccessToken {

	@JsonProperty("access_token")
	private String accessToken;
	@JsonProperty("instance_url")
	private String instanceUrl;
	@JsonProperty("id")
	private String id;
	@JsonProperty("token_type")
	private String tokenType;
	@JsonProperty("issued_at")
	private String issuedAt;
	@JsonProperty("signature")
	private String signature;
	
	@JsonProperty("access_token")
	public String getAccessToken() {
	return accessToken;
	}
	
	@JsonProperty("access_token")
	public void setAccessToken(String accessToken) {
	this.accessToken = accessToken;
	}
	
	@JsonProperty("instance_url")
	public String getInstanceUrl() {
	return instanceUrl;
	}
	
	@JsonProperty("instance_url")
	public void setInstanceUrl(String instanceUrl) {
	this.instanceUrl = instanceUrl;
	}
	
	@JsonProperty("id")
	public String getId() {
	return id;
	}
	
	@JsonProperty("id")
	public void setId(String id) {
	this.id = id;
	}
	
	@JsonProperty("token_type")
	public String getTokenType() {
	return tokenType;
	}
	
	@JsonProperty("token_type")
	public void setTokenType(String tokenType) {
	this.tokenType = tokenType;
	}
	
	@JsonProperty("issued_at")
	public String getIssuedAt() {
	return issuedAt;
	}
	
	@JsonProperty("issued_at")
	public void setIssuedAt(String issuedAt) {
	this.issuedAt = issuedAt;
	}
	
	@JsonProperty("signature")
	public String getSignature() {
	return signature;
	}
	
	@JsonProperty("signature")
	public void setSignature(String signature) {
	this.signature = signature;
	}

	public AccessToken(String accessToken, String instanceUrl, String id, String tokenType, String issuedAt,
			String signature) {
		super();
		this.accessToken = accessToken;
		this.instanceUrl = instanceUrl;
		this.id = id;
		this.tokenType = tokenType;
		this.issuedAt = issuedAt;
		this.signature = signature;
	}

	@Override
	public String toString() {
		return "AccessToken [accessToken=" + accessToken + ", instanceUrl=" + instanceUrl + ", id=" + id
				+ ", tokenType=" + tokenType + ", issuedAt=" + issuedAt + ", signature=" + signature + "]";
	}

	public AccessToken() {
		super();
	}
}
