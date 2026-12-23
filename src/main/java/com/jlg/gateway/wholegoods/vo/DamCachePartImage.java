package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;


@JsonInclude(JsonInclude.Include.NON_EMPTY)
@JsonIgnoreProperties(ignoreUnknown=true)
public class DamCachePartImage implements Serializable {

	private static final long serialVersionUID = 62455890870101113L;
	private String partNumber;
    private String urlFragment;
    private String url;
    private boolean imageNotFound = true;
    
    public String getPartNumber() {
		return partNumber;
	}
	public void setPartNumber(String partNumber) {
		this.partNumber = partNumber;
	}
	public String getUrlFragment() {
		return urlFragment;
	}
	public void setUrlFragment(String urlFragment) {
		this.urlFragment = urlFragment;
	}
	public String toString() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }
	public boolean isImageNotFound() {
		return imageNotFound;
	}
	public void setImageNotFound(boolean imageNotFound) {
		this.imageNotFound = imageNotFound;
	}
	public String getUrl() {
		return url;
	}
	public void setUrl(String url) {
		this.url = url;
	}
	public DamCachePartImage(String partNumber, String urlFragment) {
		super();
		this.partNumber = partNumber;
		this.urlFragment = urlFragment;
	}
	public DamCachePartImage(String partNumber, String urlFragment, boolean imageNotFound) {
		super();
		this.partNumber = partNumber;
		this.urlFragment = urlFragment;
		this.imageNotFound = imageNotFound;
	}
	public DamCachePartImage(String url, boolean imageNotFound) {
		super();
		this.url = url;
		this.imageNotFound = imageNotFound;
	}
	public DamCachePartImage() {
		super();
	}
	
}
