package com.jlg.gateway.wholegoods.dto.dealerlocator;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DealerLocatorResponseDTO {

	private String name;
	private String website;
	private boolean includeOnDealerLocatorC;
	private boolean includeOnServiceLocatorC;
	private boolean jlgServiceLocationC;
	private boolean authorizedServiceProviderLocationC;
	private boolean includeOnAgDealerLocatorC;
	private String servicesProvidedC;
    private DealerShippingAddress shippingAddress;
    private String phone;
    private String id;
	private String recordTypeId;
	private RecordType recordType;
	
	@JsonProperty("name")
	public String getName() {
		return name;
	}
	@JsonProperty("Name")
	public void setName(String name) {
		this.name = name;
	}
	@JsonProperty("website")
	public String getWebsite() {
		return website;
	}
	@JsonProperty("Website")
	public void setWebsite(String website) {
		this.website = website;
	}
	@JsonProperty("includeOnDealerLocator")
	public boolean isIncludeOnDealerLocatorC() {
		return includeOnDealerLocatorC;
	}
	@JsonProperty("Include_on_Dealer_Locator__c")
	public void setIncludeOnDealerLocatorC(boolean includeOnDealerLocatorC) {
		this.includeOnDealerLocatorC = includeOnDealerLocatorC;
	}
	@JsonProperty("includeOnServiceLocator")
	public boolean isIncludeOnServiceLocatorC() {
		return includeOnServiceLocatorC;
	}
	@JsonProperty("Include_on_Service_Locator__c")
	public void setIncludeOnServiceLocatorC(boolean includeOnServiceLocatorC) {
		this.includeOnServiceLocatorC = includeOnServiceLocatorC;
	}
	@JsonProperty("jlgServiceLocation")
	public boolean isJlgServiceLocationC() {
		return jlgServiceLocationC;
	}
	@JsonProperty("JLG_Service_Location__c")
	public void setJlgServiceLocationC(boolean jlgServiceLocationC) {
		this.jlgServiceLocationC = jlgServiceLocationC;
	}
	@JsonProperty("authorizedServiceProviderLocation")
	public boolean isAuthorizedServiceProviderLocationC() {
		return authorizedServiceProviderLocationC;
	}
	@JsonProperty("Authorized_Service_Provider_Location__c")
	public void setAuthorizedServiceProviderLocationC(boolean authorizedServiceProviderLocationC) {
		this.authorizedServiceProviderLocationC = authorizedServiceProviderLocationC;
	}
	@JsonProperty("servicesProvided")
	public String getServicesProvidedC() {
		return servicesProvidedC;
	}
	@JsonProperty("Services_Provided__c")
	public void setServicesProvidedC(String servicesProvidedC) {
		this.servicesProvidedC = servicesProvidedC;
	}
	@JsonProperty("shippingAddress")
	public DealerShippingAddress getShippingAddress() {
		return shippingAddress;
	}
	@JsonProperty("ShippingAddress")
	public void setShippingAddress(DealerShippingAddress shippingAddress) {
		this.shippingAddress = shippingAddress;
	}
	@JsonProperty("id")
	public String getId() {
		return id;
	}
	@JsonProperty("Id")
	public void setId(String id) {
		this.id = id;
	}
	@JsonProperty("phone")
	public String getPhone() {
		return phone;
	}
	@JsonProperty("Phone")
	public void setPhone(String phone) {
		this.phone = phone;
	}

	@JsonProperty("recordTypeId")
	public String getRecordTypeId() {
		return recordTypeId;
	}

	@JsonProperty("RecordTypeId")
	public void setRecordTypeId(String recordTypeId) {
		this.recordTypeId = recordTypeId;
	}

	@JsonProperty("recordType")
	public RecordType getRecordType() {
		return recordType;
	}

	@JsonProperty("RecordType")
	public void setRecordType(RecordType recordType) {
		this.recordType = recordType;
	}

	@JsonProperty("includeOnAgDealerLocatorC")
	public boolean isIncludeOnAgDealerLocatorC() {
		return includeOnAgDealerLocatorC;
	}

	@JsonProperty("Include_on_Ag_Dealer_Locator__c")
	public void setIncludeOnAgDealerLocatorC(boolean includeOnAgDealerLocatorC) {
		this.includeOnAgDealerLocatorC = includeOnAgDealerLocatorC;
	}
}
