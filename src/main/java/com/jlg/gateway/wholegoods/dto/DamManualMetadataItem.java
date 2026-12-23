package com.jlg.gateway.wholegoods.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DamManualMetadataItem {

    @JsonProperty("title")
    private String title;

    @JsonProperty("sourceUrl")
    private String sourceUrl;

    @JsonProperty("lastModified")
    private String lastModified;

    @JsonProperty("additionalMetadata")
    private Map<String, DamAssetMetaField> additionalMetadata;

    @JsonProperty("itemId")
    private Long itemId;

    @JsonProperty("assetId")
    private Long assetId;

    @JsonProperty("fileSize")
    private Long fileSize;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getLastModified() {
        return lastModified;
    }

    public void setLastModified(String lastModified) {
        this.lastModified = lastModified;
    }

    public Map<String, DamAssetMetaField> getAdditionalMetadata() {
        return additionalMetadata;
    }

    public void setAdditionalMetadata(Map<String, DamAssetMetaField> additionalMetadata) {
        this.additionalMetadata = additionalMetadata;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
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