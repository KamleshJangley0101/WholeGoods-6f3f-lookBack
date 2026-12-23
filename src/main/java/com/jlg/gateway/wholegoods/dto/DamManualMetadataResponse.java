package com.jlg.gateway.wholegoods.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DamManualMetadataResponse {

    @JsonProperty("items")
    private List<DamManualMetadataItem> items;

    @JsonProperty("total")
    private Integer total;

    @JsonProperty("trueTotal")
    private Integer trueTotal;

    public List<DamManualMetadataItem> getItems() {
        return items;
    }

    public void setItems(List<DamManualMetadataItem> items) {
        this.items = items;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public Integer getTrueTotal() {
        return trueTotal;
    }

    public void setTrueTotal(Integer trueTotal) {
        this.trueTotal = trueTotal;
    }
}