package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "Key" node within CreateResponse of a successful product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegKey {

    @JsonProperty("Property")
    private ProductRegKeyProperty property;

    public ProductRegKeyProperty getProperty() {
        return property;
    }

    public void setProperty(ProductRegKeyProperty property) {
        this.property = property;
    }
}

