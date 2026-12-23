package com.jlg.gateway.wholegoods.vo;

/**
 * A single message (error / warning / info) returned by product registration.
 */
public class ProductRegistrationMessageVO {

    private String type;
    private String text;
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

