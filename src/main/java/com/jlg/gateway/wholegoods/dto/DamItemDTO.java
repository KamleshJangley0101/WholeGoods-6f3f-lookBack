package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(Include.NON_EMPTY)
public class DamItemDTO implements Serializable{
	private static final long serialVersionUID = -2162405426271319415L;
	
	private String downloadSource;
	//private String accessKey;
	private String thumb;
	private String imagePreview;
	private String assetType;
	private String accessKey;
	
	private String itemId;
	private String assetId;
	private String name;
	
	private String importDate;
	
	private String sortIndex;
	private boolean deleted;	
	private boolean publicViewable;
	private boolean imageNotFound = true;

	

	public String getAccessKey() {
		return accessKey;
	}

	public void setAccessKey(String accessKey) {
		this.accessKey = accessKey;
	}

	public String getThumb() {
		return thumb;
	}

	public void setThumb(String thumb) {
		this.thumb = thumb;
	}

	public String getItemId() {
		return itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getAssetId() {
		return assetId;
	}

	public void setAssetId(String assetId) {
		this.assetId = assetId;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAssetType() {
		return assetType;
	}

	public void setAssetType(String assetType) {
		this.assetType = assetType;
	}

	public String getImportDate() {
		return importDate;
	}

	public void setImportDate(String importDate) {
		this.importDate = importDate;
	}
	
	

	public String getSortIndex() {
		return sortIndex;
	}

	public void setSortIndex(String sortIndex) {
		this.sortIndex = sortIndex;
	}

	public boolean isDeleted() {
		return deleted;
	}

	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public boolean isPublicViewable() {
		return publicViewable;
	}

	public void setPublicViewable(boolean publicViewable) {
		this.publicViewable = publicViewable;
	}
	

	public boolean isImageNotFound() {
		return imageNotFound;
	}

	public void setImageNotFound(boolean imageNotFound) {
		this.imageNotFound = imageNotFound;
	}
	

	public String getDownloadSource() {
		return downloadSource;
	}

	public void setDownloadSource(String downloadSource) {
		this.downloadSource = downloadSource;
	}
	

	public String getImagePreview() {
		return imagePreview;
	}

	public void setImagePreview(String imagePreview) {
		this.imagePreview = imagePreview;
	}

	@Override
	public String toString() {
		return "DamItemDTO [downloadSource=" + downloadSource + ", thumb=" + thumb + ", imagePreview=" + imagePreview
				+ ", assetType=" + assetType + ", accessKey=" + accessKey + ", itemId=" + itemId + ", assetId="
				+ assetId + ", name=" + name + ", importDate=" + importDate + ", sortIndex=" + sortIndex + ", deleted="
				+ deleted + ", publicViewable=" + publicViewable + ", imageNotFound=" + imageNotFound + "]";
	}


}
