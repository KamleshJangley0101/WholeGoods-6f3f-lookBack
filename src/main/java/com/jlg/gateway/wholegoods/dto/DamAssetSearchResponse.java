package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(Include.NON_EMPTY)
public class DamAssetSearchResponse implements Serializable{
	
	private static final long serialVersionUID = -5804716096506350738L;
	private String success;
	private String error;
	private String total;
	private List<DamAssetItem> items;
	private List<DamAssetItem> images;
	private List<DamAssetItem> zips;
	
	public String getSuccess() {
		return success;
	}
	public void setSuccess(String success) {
		this.success = success;
	}
	
	public String getError() {
		return error;
	}
	public void setError(String error) {
		this.error = error;
	}
	
	public List<DamAssetItem> getItems() {
		return items;
	}
	public void setItems(List<DamAssetItem> items) {
		this.items = items;
	}
	public List<DamAssetItem> getImages() {
		return images;
	}
	public void setImages(List<DamAssetItem> images) {
		this.images = images;
	}
	public List<DamAssetItem> getZips() {
		return zips;
	}
	public void setZips(List<DamAssetItem> zips) {
		this.zips = zips;
	}
	public String getTotal() {
		return total;
	}
	public void setTotal(String total) {
		this.total = total;
	}
	@Override
	public String toString() {
		return "DamResponseDTO [success=" + success + ", error=" + error + ", total=" + total + ", items=" + items
				+ ", images=" + images + ", zips=" + zips + "]";
	}
	
}
