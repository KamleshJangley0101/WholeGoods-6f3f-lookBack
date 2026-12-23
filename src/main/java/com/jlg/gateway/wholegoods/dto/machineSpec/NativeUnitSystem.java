package com.jlg.gateway.wholegoods.dto.machineSpec;

import com.fasterxml.jackson.annotation.JsonProperty;

public class NativeUnitSystem {
    @JsonProperty("Value")
    private String value;

    @JsonProperty("Display")
    private String display;

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDisplay() {
        return display;
    }

    public void setDisplay(String display) {
        this.display = display;
    }
}
