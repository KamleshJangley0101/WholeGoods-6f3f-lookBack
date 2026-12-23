package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "Response" node of the product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegResponse {

    private String sessionHandle;
    private String workHandle;
    private String systemTimestamp;
    private String systemTimeZoneOffset;
    private Boolean hasErrors;
    private Boolean hasWarnings;

    @JsonProperty("CreateResponse")
    private ProductRegCreateResponse createResponse;

    public String getSessionHandle() {
        return sessionHandle;
    }

    public void setSessionHandle(String sessionHandle) {
        this.sessionHandle = sessionHandle;
    }

    public String getWorkHandle() {
        return workHandle;
    }

    public void setWorkHandle(String workHandle) {
        this.workHandle = workHandle;
    }

    public String getSystemTimestamp() {
        return systemTimestamp;
    }

    public void setSystemTimestamp(String systemTimestamp) {
        this.systemTimestamp = systemTimestamp;
    }

    public String getSystemTimeZoneOffset() {
        return systemTimeZoneOffset;
    }

    public void setSystemTimeZoneOffset(String systemTimeZoneOffset) {
        this.systemTimeZoneOffset = systemTimeZoneOffset;
    }

    public Boolean getHasErrors() {
        return hasErrors;
    }

    public void setHasErrors(Boolean hasErrors) {
        this.hasErrors = hasErrors;
    }

    public Boolean getHasWarnings() {
        return hasWarnings;
    }

    public void setHasWarnings(Boolean hasWarnings) {
        this.hasWarnings = hasWarnings;
    }

    public ProductRegCreateResponse getCreateResponse() {
        return createResponse;
    }

    public void setCreateResponse(ProductRegCreateResponse createResponse) {
        this.createResponse = createResponse;
    }
}

