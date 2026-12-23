package com.jlg.gateway.wholegoods.dto.productRegistration;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jlg.gateway.wholegoods.dto.picklist.SystemLinkRequest;

public class IonProductRegistrationDTO {
    private ProductRegSystemLinkRequest systemLink;


    public ProductRegSystemLinkRequest getSystemLink() {
        return systemLink;
    }

    public void setSystemLink(ProductRegSystemLinkRequest systemLink) {
        this.systemLink = systemLink;
    }


}
