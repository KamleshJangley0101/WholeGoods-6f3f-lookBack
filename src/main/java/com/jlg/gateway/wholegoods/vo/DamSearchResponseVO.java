package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.jlg.gateway.wholegoods.dto.ARMachineDTO;
import com.jlg.gateway.wholegoods.dto.DamItemDTO;

@JsonInclude(Include.NON_EMPTY)
public class DamSearchResponseVO implements Serializable{
	private static final long serialVersionUID = -5758774131307386260L;

	private String zipUrl;
	private String partSourceUrl; //partThumbUrl;
	private boolean imageNotFound;
	
	private List<String> zipUrls;
	private List<DamItemDTO> damItems;
	
	private List<ARMachineDTO> arMetadata;

	public String getZipUrl() {
		return zipUrl;
	}

	public void setZipUrl(String zipUrl) {
		this.zipUrl = zipUrl;
	}

	public List<String> getZipUrls() {
		return zipUrls;
	}

	public void setZipUrls(List<String> zipUrls) {
		this.zipUrls = zipUrls;
	}
	
	public List<ARMachineDTO> getArMetadata() {
		return arMetadata;
	}

	public void setArMetadata(List<ARMachineDTO> arMetadata) {
		this.arMetadata = arMetadata;
	}

	public String getPartSourceUrl() {
		return partSourceUrl;
	}

	public void setPartSourceUrl(String partSourceUrl) {
		this.partSourceUrl = partSourceUrl;
	}

	public boolean isImageNotFound() {
		return imageNotFound;
	}

	public void setImageNotFound(boolean imageNotFound) {
		this.imageNotFound = imageNotFound;
	}

	public DamSearchResponseVO(List<ARMachineDTO> arMetadata, String nothing) {
		super();
		this.arMetadata = arMetadata;
	}

	public DamSearchResponseVO(String zipUrl) {
		super();
		this.zipUrl = zipUrl;
	}

	/*
	public DamSearchResponseVO(List<String> zipUrls) {
		super();
		this.zipUrls = zipUrls;
	}
	*/

	public DamSearchResponseVO() {
		super();
	}
	

	public List<DamItemDTO> getDamItems() {
		return damItems;
	}

	public void setDamItems(List<DamItemDTO> damItems) {
		this.damItems = damItems;
	}

	public DamSearchResponseVO(String partSourceUrl, boolean imageNotFound) {
		super();
		this.partSourceUrl = partSourceUrl;
		this.imageNotFound = imageNotFound;
	}

	public DamSearchResponseVO(List<DamItemDTO> damItems) {
		super();
		this.damItems = damItems;
	}
	
}