package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps an entry of the "Message" array within the Exception node.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegMessage {

    private String type;

    @JsonProperty("Text")
    private String text;

    @JsonProperty("DetailedText")
    private String detailedText;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getDetailedText() {
        return detailedText;
    }

    public void setDetailedText(String detailedText) {
        this.detailedText = detailedText;
    }
}

