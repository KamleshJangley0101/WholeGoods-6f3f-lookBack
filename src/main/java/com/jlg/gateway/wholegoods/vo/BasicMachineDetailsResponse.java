package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BasicMachineDetailsResponse implements Serializable {

    private String model;
    private String  actualShipDate;
    private List<Configuration> aConfiguration;

    public String getModel() {
        return model;
    }
    public void setModel(String model) {
        this.model = model;
    }
    public String getActualShipDate() {
        return actualShipDate;
    }
    public void setActualShipDate(String actualShipDate) {
        this.actualShipDate = actualShipDate;
    }
    public List<Configuration> getaConfiguration() {
        return aConfiguration;
    }
    public void setaConfiguration(List<Configuration> aConfiguration) {
        this.aConfiguration = aConfiguration;
    }
}
