package com.jlg.gateway.wholegoods.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class DamJLGManualResponse {

    @JsonProperty("name")
    private String name;

    @JsonProperty("manualType")
    private List<String> manualType;

    @JsonProperty("downloadUrl")
    private String downloadUrl;

    @JsonProperty("lastModifiedDate")
    private String lastModifiedDate;

    @JsonProperty("techPubPartNumber")
    private String techPubPartNumber;

    @JsonProperty("techPubFileName")
    private String techPubFileName;

    @JsonProperty("manualLanguage")
    private List<String> manualLanguage;

    @JsonProperty("modelSeriesJLG")
    private List<String> modelSeriesJLG;

    @JsonProperty("pvc")
    private String pvc;

    @JsonProperty("modelNumberJLG")
    private List<String> modelNumberJLG;

    @JsonProperty("marketingBrand")
    private List<String> marketingBrand;

    @JsonProperty("safetyApprovalNote")
    private String safetyApprovalNote;

    @JsonProperty("legalApprovalNote")
    private String legalApprovalNote;

    @JsonProperty("modelTypeJLG")
    private List<String> modelTypeJLG;

    @JsonProperty("serialNumberRangeStart")
    private String serialNumberRangeStart;

    @JsonProperty("serialNumberRangeEnd")
    private String serialNumberRangeEnd;

    @JsonProperty("revision")
    private String revision;

    @JsonProperty("safetySpecification")
    private List<String> safetySpecification;

    @JsonProperty("productCode")
    private List<String> productCode;

    @JsonProperty("assetId")
    private Long assetId;

    @JsonProperty("fileSize")
    private Long fileSize;

    // Getters and Setters

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getManualType() {
        return manualType;
    }

    public void setManualType(List<String> manualType) {
        this.manualType = manualType;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public String getLastModifiedDate() {
        return lastModifiedDate;
    }

    public void setLastModifiedDate(String lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    public String getTechPubPartNumber() {
        return techPubPartNumber;
    }

    public void setTechPubPartNumber(String techPubPartNumber) {
        this.techPubPartNumber = techPubPartNumber;
    }

    public String getTechPubFileName() {
        return techPubFileName;
    }

    public void setTechPubFileName(String techPubFileName) {
        this.techPubFileName = techPubFileName;
    }

    public List<String> getManualLanguage() {
        return manualLanguage;
    }

    public void setManualLanguage(List<String> manualLanguage) {
        this.manualLanguage = manualLanguage;
    }

    public List<String> getModelSeriesJLG() {
        return modelSeriesJLG;
    }

    public void setModelSeriesJLG(List<String> modelSeriesJLG) {
        this.modelSeriesJLG = modelSeriesJLG;
    }

    public String getPvc() {
        return pvc;
    }

    public void setPvc(String pvc) {
        this.pvc = pvc;
    }

    public List<String> getModelNumberJLG() {
        return modelNumberJLG;
    }

    public void setModelNumberJLG(List<String> modelNumberJLG) {
        this.modelNumberJLG = modelNumberJLG;
    }

    public List<String> getMarketingBrand() {
        return marketingBrand;
    }

    public void setMarketingBrand(List<String> marketingBrand) {
        this.marketingBrand = marketingBrand;
    }

    public String getSafetyApprovalNote() {
        return safetyApprovalNote;
    }

    public void setSafetyApprovalNote(String safetyApprovalNote) {
        this.safetyApprovalNote = safetyApprovalNote;
    }

    public String getLegalApprovalNote() {
        return legalApprovalNote;
    }

    public void setLegalApprovalNote(String legalApprovalNote) {
        this.legalApprovalNote = legalApprovalNote;
    }

    public List<String> getModelTypeJLG() {
        return modelTypeJLG;
    }

    public void setModelTypeJLG(List<String> modelTypeJLG) {
        this.modelTypeJLG = modelTypeJLG;
    }

    public String getRevision() {
        return revision;
    }

    public void setRevision(String revision) {
        this.revision = revision;
    }

    public String getserialNumberRangeStart() {
        return serialNumberRangeStart;
    }

    public void setserialNumberRangeStart(String serialNumberRangeStart) {
        this.serialNumberRangeStart = serialNumberRangeStart;
    }

    public String getserialNumberRangeEnd() {
        return serialNumberRangeEnd;
    }

    public void setserialNumberRangeEnd(String serialNumberRangeEnd) {
        this.serialNumberRangeEnd = serialNumberRangeEnd;
    }

    public List<String> getSafetySpecification() {
        return safetySpecification;
    }

    public void setSafetySpecification(List<String> safetySpecification) {
        this.safetySpecification = safetySpecification;
    }

    public List<String> getProductCode() {
        return productCode;
    }

    public void setProductCode(List<String> productCode) {
        this.productCode = productCode;
    }

    public Long getAssetId() {
        return assetId;
    }

    public void setAssetId(Long assetId) {
        this.assetId = assetId;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }
}