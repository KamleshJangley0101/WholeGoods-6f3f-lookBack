package com.jlg.gateway.wholegoods.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DamAssetMetaField {

    @JsonProperty("type")
    private Integer type;

    @JsonProperty("value")
    private String value;

    @JsonProperty("values")
    private List<DamAssetMetaOption> values;

    @JsonProperty("itemId")
    private Long itemId;

    @JsonProperty("labelId")
    private Long labelId;

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public List<DamAssetMetaOption> getValues() {
        return values;
    }

    public void setValues(List<DamAssetMetaOption> values) {
        this.values = values;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getLabelId() {
        return labelId;
    }

    public void setLabelId(Long labelId) {
        this.labelId = labelId;
    }
}