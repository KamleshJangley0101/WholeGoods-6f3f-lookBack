package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "LoginResponse" node of the product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegLoginResponse {

    private Boolean actionSucceeded;

    @JsonProperty("SessionHandle")
    private ProductRegSessionHandle sessionHandle;

    public Boolean getActionSucceeded() {
        return actionSucceeded;
    }

    public void setActionSucceeded(Boolean actionSucceeded) {
        this.actionSucceeded = actionSucceeded;
    }

    public ProductRegSessionHandle getSessionHandle() {
        return sessionHandle;
    }

    public void setSessionHandle(ProductRegSessionHandle sessionHandle) {
        this.sessionHandle = sessionHandle;
    }
}

