package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "CreateResponse" node of the product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegCreateResponse {

    private String name;
    private String requestedDomainClass;
    private Boolean actionSucceeded;

    @JsonProperty("Exception")
    private ProductRegException exception;

    @JsonProperty("Key")
    private ProductRegKey key;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRequestedDomainClass() {
        return requestedDomainClass;
    }

    public void setRequestedDomainClass(String requestedDomainClass) {
        this.requestedDomainClass = requestedDomainClass;
    }

    public Boolean getActionSucceeded() {
        return actionSucceeded;
    }

    public void setActionSucceeded(Boolean actionSucceeded) {
        this.actionSucceeded = actionSucceeded;
    }

    public ProductRegException getException() {
        return exception;
    }

    public void setException(ProductRegException exception) {
        this.exception = exception;
    }

    public ProductRegKey getKey() {
        return key;
    }

    public void setKey(ProductRegKey key) {
        this.key = key;
    }
}

