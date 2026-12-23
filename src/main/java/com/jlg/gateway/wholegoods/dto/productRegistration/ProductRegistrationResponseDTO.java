package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Root object for the product registration response returned by System-Link (ION).
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegistrationResponseDTO {

    @JsonProperty("System-Link")
    private ProductRegSystemLink systemLink;

    public ProductRegSystemLink getSystemLink() {
        return systemLink;
    }

    public void setSystemLink(ProductRegSystemLink systemLink) {
        this.systemLink = systemLink;
    }
}

