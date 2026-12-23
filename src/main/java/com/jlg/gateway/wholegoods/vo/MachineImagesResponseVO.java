package com.jlg.gateway.wholegoods.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import java.util.List;


public class MachineImagesResponseVO {
    @NotNull(message = "The images list response cannot be null.")
    @JsonProperty("images")
    private List<ImagesVO> images;

    public MachineImagesResponseVO(List<ImagesVO> imagesList) {
        this.images = imagesList;
    }

    public List<ImagesVO> getImages() {
        return images;
    }

    public void setImages(List<ImagesVO> images) {
        this.images = images;
    }

	public MachineImagesResponseVO() {
		super();
	}
    
}
