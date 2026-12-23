package com.jlg.gateway.wholegoods.dto.productRegistration;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Maps the "Exception" node of the product registration response.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductRegException {

    private String name;

    @JsonProperty("Text")
    private String text;

    @JsonProperty("Message")
    private List<ProductRegMessage> messages;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<ProductRegMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ProductRegMessage> messages) {
        this.messages = messages;
    }
}

