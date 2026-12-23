package com.jlg.gateway.wholegoods.vo;

/**
 * Client-facing response for the product registration service.
 */
public class ProductRegistrationResponseVO {

    private boolean success;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
