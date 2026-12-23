package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Configuration implements Serializable {

    private String sequence;
    private String optionClass;
    private String optionCode;
    private String aNumber;
    private String productCode;
    private String combinedClassCode;
    private String classDescription;
    private String accessoryFlag;
    
    public String getSequence() {
        return sequence;
    }

    public void setSequence(String sequence) {
        this.sequence = sequence;
    }

    public String getOptionClass() {
        return optionClass;
    }

    public void setOptionClass(String optionClass) {
        this.optionClass = optionClass;
    }

    public String getOptionCode() {
        return optionCode;
    }

    public void setOptionCode(String optionCode) {
        this.optionCode = optionCode;
    }

    public String getaNumber() {
        return aNumber;
    }

    public void setaNumber(String aNumber) {
        this.aNumber = aNumber;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getCombinedClassCode() {
        return combinedClassCode;
    }

    public void setCombinedClassCode(String combinedClassCode) {
        this.combinedClassCode = combinedClassCode;
    }

    public String getClassDescription() {
        return classDescription;
    }

    public void setClassDescription(String classDescription) {
        this.classDescription = classDescription;
    }

    public String getAccessoryFlag() {
        return accessoryFlag;
    }

    public void setAccessoryFlag(String accessoryFlag) {
        this.accessoryFlag = accessoryFlag;
    }
}