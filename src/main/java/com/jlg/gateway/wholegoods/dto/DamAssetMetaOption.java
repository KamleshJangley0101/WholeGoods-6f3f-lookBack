package com.jlg.gateway.wholegoods.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DamAssetMetaOption {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("label")
    private String label;

    @JsonProperty("optionValue")
    private String optionValue;

    @JsonProperty("comboId")
    private Long comboId;

    @JsonProperty("languageJoinGuid")
    private UUID languageJoinGuid;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getOptionValue() {
        return optionValue;
    }

    public void setOptionValue(String optionValue) {
        this.optionValue = optionValue;
    }

    public Long getComboId() {
        return comboId;
    }

    public void setComboId(Long comboId) {
        this.comboId = comboId;
    }

    public UUID getLanguageJoinGuid() {
        return languageJoinGuid;
    }

    public void setLanguageJoinGuid(UUID languageJoinGuid) {
        this.languageJoinGuid = languageJoinGuid;
    }
}
