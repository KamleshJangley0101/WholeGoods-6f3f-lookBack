package com.jlg.gateway.wholegoods.vo;

import jakarta.validation.constraints.NotEmpty;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(Include.NON_EMPTY)
public class ImagesVO implements Serializable {
	private static final long serialVersionUID = -8632071503699780390L;

	@NotEmpty(message = "Model number returned blank, in this case something went wrong in the api/v1/machineImages endpoint.")
    @JsonProperty("modelNumber")
    private String modelNumber;

    @NotEmpty(message="Image url returned blank, in this case something went wrong in the api/v1/machineImages endpoint.")
    @JsonProperty("imageUrl")
    private String imageUrl;
    
    @JsonProperty("heroUrl")
    private String heroUrl;

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getModelNumber() { return modelNumber; }
    public void setModelNumber(String modelNumber) {
        this.modelNumber = modelNumber;
    }
	public String getHeroUrl() { return heroUrl; }
	public void setHeroUrl(String heroUrl) {
		this.heroUrl = heroUrl;
	}
	
	public ImagesVO(
			@NotEmpty(message = "Model number returned blank, in this case something went wrong in the api/v1/machineImages endpoint.") String modelNumber,
			@NotEmpty(message = "Image url returned blank, in this case something went wrong in the api/v1/machineImages endpoint.") String imageUrl,
			String heroUrl) {
		super();
		this.modelNumber = modelNumber;
		this.imageUrl = imageUrl;
		this.heroUrl = heroUrl;
	}
	
	public ImagesVO() {
		super();
	}
	@Override
	public String toString() {
		return "ImagesVO [modelNumber=" + modelNumber + ", imageUrl=" + imageUrl + ", heroUrl=" + heroUrl + "]";
	}
	
	
}
