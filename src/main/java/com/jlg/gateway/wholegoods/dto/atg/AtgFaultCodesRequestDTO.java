package com.jlg.gateway.wholegoods.dto.atg;

import java.util.List;

public class AtgFaultCodesRequestDTO {

    private List<String> faultCodes;

    public List<String> getFaultCodes() {
        return faultCodes;
    }

    public void setFaultCodes(List<String> faultCodes) {
        this.faultCodes = faultCodes;
    }
}
