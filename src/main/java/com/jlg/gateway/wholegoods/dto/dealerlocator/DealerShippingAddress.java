package com.jlg.gateway.wholegoods.dto.dealerlocator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DealerShippingAddress {

	private String city;
	private String country;
	private String geocodeAccuracy;
	private Double latitude;
	private Double longitude;
    private String postalCode;
    private String state;
    private String street;
    
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getCountry() {
		return country;
	}
	public void setCountry(String country) {
		this.country = country;
	}
	public String getGeocodeAccuracy() {
		return geocodeAccuracy;
	}
	public void setGeocodeAccuracy(String geocodeAccuracy) {
		this.geocodeAccuracy = geocodeAccuracy;
	}
	public Double getLatitude() {
		return latitude;
	}
	public void setLatitude(Double latitude) {
		this.latitude = latitude;
	}
	public Double getLongitude() {
		return longitude;
	}
	public void setLongitude(Double longitude) {
		this.longitude = longitude;
	}
	public String getPostalCode() {
		return postalCode;
	}
	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getStreet() {
		return street;
	}
	public void setStreet(String street) {
		this.street = street;
	}
    
}
