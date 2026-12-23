package com.jlg.gateway.wholegoods.dto;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DamResponseDTO  implements Serializable{

	private static final long serialVersionUID = -3538361092645782696L;
	
	private String success;
	private String error;
	private String total;
	private List<DamItemDTO> items;
	private List<DamItemDTO> images;
	private List<DamItemDTO> zips;
	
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
	public List<DamItemDTO> getItems() {
		return items;
	}
	public void setItems(List<DamItemDTO> items) {
		this.items = items;
	}
	public List<DamItemDTO> getImages() {
		return images;
	}
	public void setImages(List<DamItemDTO> images) {
		this.images = images;
	}
	public List<DamItemDTO> getZips() {
		return zips;
	}
	public void setZips(List<DamItemDTO> zips) {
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
