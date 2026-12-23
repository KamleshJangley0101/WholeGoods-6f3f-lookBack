package com.jlg.gateway.wholegoods.rest;

import java.io.Serial;
import java.io.Serializable;

public class ProsClientError implements Serializable {

    @Serial
    private static final long serialVersionUID = -4924992484711070005L;

    private String message;
    private String stackTrace;
    private String exception;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStackTrace() {
        return stackTrace;
    }

    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }

    public String getException() {
        return exception;
    }

    public void setException(String exception) {
        this.exception = exception;
    }

}
