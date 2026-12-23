package com.jlg.gateway.wholegoods.vo;

import jakarta.validation.constraints.NotEmpty;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
public class DamAccessTokenVO implements Serializable {
	private static final long serialVersionUID = -8632071503777780390L;

	@NotEmpty(message = "Access Token returned blank, in this case something went wrong with the DAM endpoint.")
    @JsonProperty("accessToken")
    private String accessToken;

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
	
	public DamAccessTokenVO(
			@NotEmpty(message = "Access Token returned blank, in this case something went wrong with the DAM endpoint.") String accessToken) {
		super();
		this.accessToken = accessToken;
	}
	
	public DamAccessTokenVO() {
		super();
	}

	@Override
	public String toString() {
		return "DamAccessTokenVO [accessToken=" + accessToken + "]";
	}

	
}
