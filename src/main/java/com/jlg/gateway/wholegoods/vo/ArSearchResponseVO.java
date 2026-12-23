package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.jlg.gateway.wholegoods.dto.DamItemDTO;

@JsonInclude(Include.NON_EMPTY)
public class ArSearchResponseVO implements Serializable{
	private static final long serialVersionUID = -5758723731307386260L;

	private List<DamItemDTO> images;
	private List<DamItemDTO> zips;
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
	public ArSearchResponseVO() {
		super();
	}
	public ArSearchResponseVO(List<DamItemDTO> images, List<DamItemDTO> zips) {
		super();
		this.images = images;
		this.zips = zips;
	}

}
