package com.jlg.gateway.wholegoods.dto.picklist;

public class PickListDbRequestDTO {
    private String env;
    private String serialNumber;

    public String getEnv() {
        return env;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }
}
