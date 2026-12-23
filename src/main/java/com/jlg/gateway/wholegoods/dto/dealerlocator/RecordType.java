package com.jlg.gateway.wholegoods.dto.dealerlocator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RecordType {

    private String id;
    private String developerName;
    private RecordTypeAttributes attributes;

    @JsonProperty("id")
    public String getId() {
        return id;
    }

    @JsonProperty("Id")
    public void setId(String id) {
        this.id = id;
    }

    @JsonProperty("developerName")
    public String getDeveloperName() {
        return developerName;
    }

    @JsonProperty("DeveloperName")
    public void setDeveloperName(String developerName) {
        this.developerName = developerName;
    }

    public RecordTypeAttributes getAttributes() {
        return attributes;
    }

    public void setAttributes(RecordTypeAttributes attributes) {
        this.attributes = attributes;
    }
}
