package com.jlg.gateway.wholegoods.dto.picklist;

public class SystemLinkRequest {

    private PqlElements pqlElements;
    private String method;
    private String serialNumber;
    private String sessionHandle;
    private String workHandle;

    public PqlElements getPqlElements() {
        return pqlElements;
    }

    public void setPqlElements(PqlElements pqlElements) {
        this.pqlElements = pqlElements;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getSessionHandle() {
        return sessionHandle;
    }

    public void setSessionHandle(String sessionHandle) {
        this.sessionHandle = sessionHandle;
    }

    public String getWorkHandle() {
        return workHandle;
    }

    public void setWorkHandle(String workHandle) {
        this.workHandle = workHandle;
    }
}
