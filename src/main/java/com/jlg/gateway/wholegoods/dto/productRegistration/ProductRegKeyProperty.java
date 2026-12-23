package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "Property" node within the Key of a successful product registration response.
 * The {@code Value} carries the confirmation number.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegKeyProperty {

    private String path;

    @JsonProperty("Value")
    private String value;

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}

