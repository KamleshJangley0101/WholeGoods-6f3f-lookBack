package com.jlg.gateway.wholegoods.dto.atg;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AtgKnowledgeArticleResponseDTO {

    private List<AtgFaultCodeResultDTO> faultCodes;

    public List<AtgFaultCodeResultDTO> getFaultCodes() {
        return faultCodes;
    }

    public void setFaultCodes(List<AtgFaultCodeResultDTO> faultCodes) {
        this.faultCodes = faultCodes;
    }
}
