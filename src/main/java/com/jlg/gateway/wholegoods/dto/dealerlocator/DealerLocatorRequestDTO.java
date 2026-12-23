package com.jlg.gateway.wholegoods.dto.dealerlocator;

public class DealerLocatorRequestDTO {

	private Double latitude;
	private Double longitude;
	private long distance;
	private String unit;
	private boolean agLocationsOnly = false;
	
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
	public long getDistance() {
		return distance;
	}
	public void setDistance(long distance) {
		this.distance = distance;
	}
	public String getUnit() {
		return unit;
	}
	public void setUnit(String unit) {
		this.unit = unit;
	}
	public boolean isAgLocationsOnly() {
		return agLocationsOnly;
	}
	public void setAgLocationsOnly(boolean agLocationsOnly) {
		this.agLocationsOnly = agLocationsOnly;
	}
}
