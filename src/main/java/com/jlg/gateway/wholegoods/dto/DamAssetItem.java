package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(Include.NON_EMPTY)
public class DamAssetItem implements Serializable{

	private static final long serialVersionUID = 7779134450611090028L;
	//AR Search
	private String assetType;
	private String assetId;
	private String title; // was name, use freeText+"_HERO" to get the actual image
	private String itemId;
	private String uploadDate; // was importDate
	private boolean deleted;
	private String label;
	private int treeNodeId;
	private int id;
	
	//Part Image
	private String sourceUrl; //was downloadSource
	
	//Machine Images
	private String thumbnailUrl; //was thumb

	public String getAssetType() {
		return assetType;
	}

	public void setAssetType(String assetType) {
		this.assetType = assetType;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getUploadDate() {
		return uploadDate;
	}

	public void setUploadDate(String uploadDate) {
		this.uploadDate = uploadDate;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public String getSourceUrl() {
		return sourceUrl;
	}

	public void setSourceUrl(String sourceUrl) {
		this.sourceUrl = sourceUrl;
	}

	public String getThumbnailUrl() {
		return thumbnailUrl;
	}

	public void setThumbnailUrl(String thumbnailUrl) {
		this.thumbnailUrl = thumbnailUrl;
	}
	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public int getTreeNodeId() {
		return treeNodeId;
	}

	public void setTreeNodeId(int treeNodeId) {
		this.treeNodeId = treeNodeId;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	@Override
	public String toString() {
		return "DamAssetItem [assetType=" + assetType + ", assetId=" + assetId + ", title=" + title + ", itemId="
				+ itemId + ", uploadDate=" + uploadDate + ", deleted=" + deleted + ", sourceUrl=" + sourceUrl
				+ ", thumbnailUrl=" + thumbnailUrl + "]";
	}
	
}
