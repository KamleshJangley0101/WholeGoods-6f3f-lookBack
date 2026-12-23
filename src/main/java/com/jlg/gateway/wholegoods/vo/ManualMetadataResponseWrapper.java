package com.jlg.gateway.wholegoods.vo;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class ManualMetadataResponseWrapper {

    @JsonProperty("manualMetadata")
    private List<DamJLGManualResponse> manualMetadata;

    public ManualMetadataResponseWrapper() {
    }

    public ManualMetadataResponseWrapper(List<DamJLGManualResponse> manualMetadata) {
        this.manualMetadata = manualMetadata;
    }

    public List<DamJLGManualResponse> getManualMetadata() {
        return manualMetadata;
    }

    public void setManualMetadata(List<DamJLGManualResponse> manualMetadata) {
        this.manualMetadata = manualMetadata;
    }
}
