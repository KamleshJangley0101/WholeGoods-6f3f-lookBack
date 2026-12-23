package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "System-Link" node of the product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegSystemLink {

    private Integer version;
    private Integer hostVersion;

    @JsonProperty("LoginResponse")
    private ProductRegLoginResponse loginResponse;

    @JsonProperty("Response")
    private ProductRegResponse response;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public Integer getHostVersion() {
        return hostVersion;
    }

    public void setHostVersion(Integer hostVersion) {
        this.hostVersion = hostVersion;
    }

    public ProductRegLoginResponse getLoginResponse() {
        return loginResponse;
    }

    public void setLoginResponse(ProductRegLoginResponse loginResponse) {
        this.loginResponse = loginResponse;
    }

    public ProductRegResponse getResponse() {
        return response;
    }

    public void setResponse(ProductRegResponse response) {
        this.response = response;
    }
}

