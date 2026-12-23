package com.jlg.gateway.wholegoods.vo;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MachineImagesRequestVO {
    @NotEmpty(message = "modelNumber list cannot be empty.")
    @JsonProperty("modelNumbers")
    public List<String> modelNumbers;

    public List<String> getModelNumbers() {
        return modelNumbers;
    }

    @Override
    public String toString() {
        return "{" +
                "\n   modelNumbers:     \n" + modelNumbers + "\n" +
                '}';
    }
}

