package com.jlg.gateway.wholegoods.vo;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MachineDetailsResponse implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private String sessionHandle;
	private String  aItem;
	private String  actualShipDate;
	private String  availableToShipDate;
	private String  changeDate;
	private String  changeProgram;
	private String  changeTime;
	private String  changeUser;
	private String  clearedInspectionDateIndex;
	private String  company;
	private String  createDate;
	private String  createProgram;
	private String  createTime;
	private String  createUser;
	private String  currentFGWarehouse;
	private String  currentMachineOwner;
	private String  currentMachineOwnerName;
	private String  currentStatus;
	private String  customerName;
	private String  customerNumber;
	private String  customerAssetNumber;
	private String  deliveryDate;
	private String  dueDate;
	private String  eItem;
	private String  eNumberSimilarityIndex;
	private String  eqsItem;
	private String  engineeringHeld;
	private String  expectedRevenueDate;
	private String  firstActualShipDate;
	private String  flagForRemoval;
	private String  forcasting;
	private String  forecastGroup;
	private String  islOrder;
	private String  islReceiptDate;
	private String  islShipDate;
	private String  islTransferWarehouse;
	private String  invoiceDelayed;
	private String  jlgReason;
	private String  jlgTrackingNumber;
	private String  lastOEAllocatedDate;
	private String  lastOEAllocatedTime;
	private String  lastOEAllocatedUser;
	private String  lineItemSequence;
	private String lineLeadTime;
	private String location;
	private String machineLoad;
	private String machineThroughput;
	private String machineTracking;
	private String machineTracking2;
	private String manufacturer;
	private String manufacturingLineDescription;
	private String manufacturingLine;
	private String manufacturingSequence;
	private String manufacturingSite;
	private String model;
	private String oemSerialNumber;
	private String order;
	private String orderType;
	private String poSource;
	private String pvcCode;
	private String passthruItemSequence;
	private String passthruCompany;
	private String passthruCreditMemo;
	private String passthruOrderType;
	private String pendingAItem;
	private String productCode;
	private String productionFGWarehouse;
	private String productionWarehouse;
	private String requestingFGWarehouse;
	private String reservation;
	private String reserveId;
	private String ssoIdentifier;
	private String salesChangeCompany;
	private String salesChangeLineItemSequence;
	private String salesChangeOrderType;
	private String salesChangeQuote;
	private String scheduledShipDate;
	private String serialNumber;
	private String shipInPlace;
	private String specialOptionWorksheet;
	private String specialPaint;
	private String startDate;
	private String userProfile;
	private String vehicleId;
	private String weight;
	private String wipLocation;
	private String alph15AFuture;
	private String meChangeDate;
	private String meChangeProgram;
	private String meChangeTime;
	private String meChangeUser;
	private String meCreateDate;
	private String meCreateProgram;
	private String meCreateTime;
	private String meCreateUser;
	private String customerAvailableToShipDate;
	private String mePVCCode;
	private String salesChangeReason;
	private String trialATPDate;
	private String trialDueDate;
	private String trialSequence;
	private String trialStartDate;
	private String accountManager;
	private String addressLine1;
	private String addressLine2;
	private String assetReleaseNumber;
	private String available;
	private String axleConfiguration;
	private String buyFromVendor;
	private String companyContact;
	private String condition;
	private String county;
	private String currency;
	private String currentCity;
	private String currentState;
	private String customer;
	private String customerEquipmentNumber;
	private String drive;
	private String driveClass;
	private String driveCode;
	private String eqsOEMSerialNumber;
	private String eqsHoldingLine;
	private String eqsManufacturingCode1;
	private String eqsManufacturingCode2;
	private String fairMarketValue;
	private String faxNumber;
	private String fuelType;
	private String fuelType2;
	private String fuelTypeClass;
	private String hours;
	private String item;
	private String level1Price;
	private String level2Price;
	private String level3Price;
	private String msoReceipt;
	private String pkManufacturer;
	private String model2;
	private String options;
	private String order2;
	private String originDate;
	private String originalCityLocation;
	private String originalStateLocation;
	private String packageAuthorization;
	private String packageName;
	private String phoneNumber;
	private String platformHeight;
	private String processed;
	private String purchasingWarehouse;
	private String quotedPrice;
	private String receiptDate;
	private String ssoId;
	private String salesDiscount;
	private String salesRepresentative;
	private String seller;
	private String shipTo;
	private String trackingNumber;
	private String type;
	private String type2;
	private String typeClass;
	private String usedEquipmentWarehouse;
	private String vehicleId2;
	private String verifiedLocation;
	private String year;
	private String address1;
	private String address2;
	private String address3;
	private String city;
	private String code;
	private String comCustomerNumber;
	private String comShipToNumber;
	private String countryCode;
	private String owChangeDate;
	private String owChangeTime;
	private String owChangedByProgram;
	private String owChangedByUser;
	private String email;
	private String fax;
	private String owManufacturer;
	private String name;
	private String ownerShipDate;
	private String phone;
	private String state;
	private String zipCode;
	private String acctDisplay;
	private String acctDisplayOrder;
	private String pmActive;
	private String forecastProduct;
	private String vinOrPinRequired;
	private String militaryProduct;
	private String itemClass;
	private String forecastGroupProduct;
	private String dpas;
	private String stabilityRatio;
	private String jpcsConfigurator;
	private String catsnPrefix;
	private String mfgBrandName;
	private String ausMarkup;
	private String baseDiscount;
	private String pmWeight;
	private String pmCompany;
	private String forecastEntry;
	private String forecastEntryOrder;
	private String mcoPrint;
	private String motorFreight;
	private String motorFreightId;
	private String parentItem;
	private String productDate;
	private String pmDescription;
	private String familyCode;
	private String lineCode;
	private String salesGroup;
	private String serviceWhse;
	private String transportWheels;
	private String ukMarkup;
	private String suspended;
	private String pfActive;
	private String consignmentWhse;
	private String pfDescription;
	private String warrantyClaims;
	private String activeCode;
	private String buildDate;
	private String w3Description;
	private String endOfWarrantyDate;
	private String extLaborEOWDate;
	private String extPartsEOWDate;
	private String extPowertrainEOWDate;
	private String w3Hours;
	private String insLaborEOWDate;
	private String insPartsEOWDate;
	private String insPowertrainEOWDate;
	private String lastWarrantyDate;
	private String machCertificationDate;
	private String machineTrackingNumber;
	private String newMachineInspectionDate;
	private String w3ProductCode;
	private String retrofitAmtLessThan90DayTotal;
	private String retrofitAmtMoreThan90DayTotal;
	private String retrofitOccurances;
	private String retrofitPercent;
	private String sicCode;
	private String serviceOrInspectionDate1;
	private String serviceOrInspectionDate2;
	private String serviceOrInspectionDate3;
	private String serviceOrInspectionDate4;
	private String stdLaborEOWDate;
	private String stdPartsEOWDate;
	private String stdPowertrainEOWDate;
	private String thirdPartyInsurerFlag;
	private String travelCapHours;
	private String warSequenceNumber;
	private String warrantyAmtLessThan90DayTotal;
	private String warrantyAmtMoreThan90DayTotal;
	private String warrantyAmtClaimed;
	private String warrantyAmtLabor;
	private String warrantyAmtOther;
	private String warrantyAmtParts;
	private String warrantyAmtTravel;
	private String warrantyOccourances;
	private String warrantyPercent;
	private String warrantyStartDate;
	private String modelYear;
	private List<MachineStatus> psrMachineStatus;
	private List<MachineConfiguration> aConfiguration;
	private List<MachinePaintConfiguration> aPaintConfiguration;
	private List<MachineSafetyWarranty> safetyWarranty;
	private List<ComponentSerial> componentSerial;
	
	public String getaItem() {
		return aItem;
	}
	public void setaItem(String aItem) {
		this.aItem = aItem;
	}
	public String getActualShipDate() {
		return actualShipDate;
	}
	public void setActualShipDate(String actualShipDate) {
		this.actualShipDate = actualShipDate;
	}
	public String getAvailableToShipDate() {
		return availableToShipDate;
	}
	public void setAvailableToShipDate(String availableToShipDate) {
		this.availableToShipDate = availableToShipDate;
	}
	public String getChangeDate() {
		return changeDate;
	}
	public void setChangeDate(String changeDate) {
		this.changeDate = changeDate;
	}
	public String getChangeProgram() {
		return changeProgram;
	}
	public void setChangeProgram(String changeProgram) {
		this.changeProgram = changeProgram;
	}
	public String getChangeTime() {
		return changeTime;
	}
	public void setChangeTime(String changeTime) {
		this.changeTime = changeTime;
	}
	public String getChangeUser() {
		return changeUser;
	}
	public void setChangeUser(String changeUser) {
		this.changeUser = changeUser;
	}
	public String getClearedInspectionDateIndex() {
		return clearedInspectionDateIndex;
	}
	public void setClearedInspectionDateIndex(String clearedInspectionDateIndex) {
		this.clearedInspectionDateIndex = clearedInspectionDateIndex;
	}
	public String getCompany() {
		return company;
	}
	public void setCompany(String company) {
		this.company = company;
	}
	public String getCreateDate() {
		return createDate;
	}
	public void setCreateDate(String createDate) {
		this.createDate = createDate;
	}
	public String getCreateProgram() {
		return createProgram;
	}
	public void setCreateProgram(String createProgram) {
		this.createProgram = createProgram;
	}
	public String getCreateTime() {
		return createTime;
	}
	public void setCreateTime(String createTime) {
		this.createTime = createTime;
	}
	public String getCreateUser() {
		return createUser;
	}
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}
	public String getCurrentFGWarehouse() {
		return currentFGWarehouse;
	}
	public void setCurrentFGWarehouse(String currentFGWarehouse) {
		this.currentFGWarehouse = currentFGWarehouse;
	}
	public String getCurrentMachineOwner() {
		return currentMachineOwner;
	}
	public void setCurrentMachineOwner(String currentMachineOwner) {
		this.currentMachineOwner = currentMachineOwner;
	}
	public String getCurrentMachineOwnerName() {
		return currentMachineOwnerName;
	}
	public void setCurrentMachineOwnerName(String currentMachineOwnerName) {
		this.currentMachineOwnerName = currentMachineOwnerName;
	}
	public String getCurrentStatus() {
		return currentStatus;
	}
	public void setCurrentStatus(String currentStatus) {
		this.currentStatus = currentStatus;
	}
	public String getCustomerName() {
		return customerName;
	}
	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}
	public String getCustomerNumber() {
		return customerNumber;
	}
	public void setCustomerNumber(String customerNumber) {
		this.customerNumber = customerNumber;
	}
	public String getDeliveryDate() {
		return deliveryDate;
	}
	public void setDeliveryDate(String deliveryDate) {
		this.deliveryDate = deliveryDate;
	}
	public String getDueDate() {
		return dueDate;
	}
	public void setDueDate(String dueDate) {
		this.dueDate = dueDate;
	}
	public String geteItem() {
		return eItem;
	}
	public void seteItem(String eItem) {
		this.eItem = eItem;
	}
	public String geteNumberSimilarityIndex() {
		return eNumberSimilarityIndex;
	}
	public void seteNumberSimilarityIndex(String eNumberSimilarityIndex) {
		this.eNumberSimilarityIndex = eNumberSimilarityIndex;
	}
	public String getEqsItem() {
		return eqsItem;
	}
	public void setEqsItem(String eqsItem) {
		this.eqsItem = eqsItem;
	}
	public String getEngineeringHeld() {
		return engineeringHeld;
	}
	public void setEngineeringHeld(String engineeringHeld) {
		this.engineeringHeld = engineeringHeld;
	}
	public String getExpectedRevenueDate() {
		return expectedRevenueDate;
	}
	public void setExpectedRevenueDate(String expectedRevenueDate) {
		this.expectedRevenueDate = expectedRevenueDate;
	}
	public String getFirstActualShipDate() {
		return firstActualShipDate;
	}
	public void setFirstActualShipDate(String firstActualShipDate) {
		this.firstActualShipDate = firstActualShipDate;
	}
	public String getFlagForRemoval() {
		return flagForRemoval;
	}
	public void setFlagForRemoval(String flagForRemoval) {
		this.flagForRemoval = flagForRemoval;
	}
	public String getForcasting() {
		return forcasting;
	}
	public void setForcasting(String forcasting) {
		this.forcasting = forcasting;
	}
	public String getForecastGroup() {
		return forecastGroup;
	}
	public void setForecastGroup(String forecastGroup) {
		this.forecastGroup = forecastGroup;
	}
	public String getIslOrder() {
		return islOrder;
	}
	public void setIslOrder(String islOrder) {
		this.islOrder = islOrder;
	}
	public String getIslReceiptDate() {
		return islReceiptDate;
	}
	public void setIslReceiptDate(String islReceiptDate) {
		this.islReceiptDate = islReceiptDate;
	}
	public String getIslShipDate() {
		return islShipDate;
	}
	public void setIslShipDate(String islShipDate) {
		this.islShipDate = islShipDate;
	}
	public String getIslTransferWarehouse() {
		return islTransferWarehouse;
	}
	public void setIslTransferWarehouse(String islTransferWarehouse) {
		this.islTransferWarehouse = islTransferWarehouse;
	}
	public String getInvoiceDelayed() {
		return invoiceDelayed;
	}
	public void setInvoiceDelayed(String invoiceDelayed) {
		this.invoiceDelayed = invoiceDelayed;
	}
	public String getJlgReason() {
		return jlgReason;
	}
	public void setJlgReason(String jlgReason) {
		this.jlgReason = jlgReason;
	}
	public String getJlgTrackingNumber() {
		return jlgTrackingNumber;
	}
	public void setJlgTrackingNumber(String jlgTrackingNumber) {
		this.jlgTrackingNumber = jlgTrackingNumber;
	}
	public String getLastOEAllocatedDate() {
		return lastOEAllocatedDate;
	}
	public void setLastOEAllocatedDate(String lastOEAllocatedDate) {
		this.lastOEAllocatedDate = lastOEAllocatedDate;
	}
	public String getLastOEAllocatedTime() {
		return lastOEAllocatedTime;
	}
	public void setLastOEAllocatedTime(String lastOEAllocatedTime) {
		this.lastOEAllocatedTime = lastOEAllocatedTime;
	}
	public String getLastOEAllocatedUser() {
		return lastOEAllocatedUser;
	}
	public void setLastOEAllocatedUser(String lastOEAllocatedUser) {
		this.lastOEAllocatedUser = lastOEAllocatedUser;
	}
	public String getLineItemSequence() {
		return lineItemSequence;
	}
	public void setLineItemSequence(String lineItemSequence) {
		this.lineItemSequence = lineItemSequence;
	}
	public String getLineLeadTime() {
		return lineLeadTime;
	}
	public void setLineLeadTime(String lineLeadTime) {
		this.lineLeadTime = lineLeadTime;
	}
	public String getLocation() {
		return location;
	}
	public void setLocation(String location) {
		this.location = location;
	}
	public String getMachineLoad() {
		return machineLoad;
	}
	public void setMachineLoad(String machineLoad) {
		this.machineLoad = machineLoad;
	}
	public String getMachineThroughput() {
		return machineThroughput;
	}
	public void setMachineThroughput(String machineThroughput) {
		this.machineThroughput = machineThroughput;
	}
	public String getMachineTracking() {
		return machineTracking;
	}
	public void setMachineTracking(String machineTracking) {
		this.machineTracking = machineTracking;
	}
	public String getMachineTracking2() {
		return machineTracking2;
	}
	public void setMachineTracking2(String machineTracking2) {
		this.machineTracking2 = machineTracking2;
	}
	public String getManufacturer() {
		return manufacturer;
	}
	public void setManufacturer(String manufacturer) {
		this.manufacturer = manufacturer;
	}
	public String getManufacturingLineDescription() {
		return manufacturingLineDescription;
	}
	public void setManufacturingLineDescription(String manufacturingLineDescription) {
		this.manufacturingLineDescription = manufacturingLineDescription;
	}
	public String getManufacturingLine() {
		return manufacturingLine;
	}
	public void setManufacturingLine(String manufacturingLine) {
		this.manufacturingLine = manufacturingLine;
	}
	public String getManufacturingSequence() {
		return manufacturingSequence;
	}
	public void setManufacturingSequence(String manufacturingSequence) {
		this.manufacturingSequence = manufacturingSequence;
	}
	public String getManufacturingSite() {
		return manufacturingSite;
	}
	public void setManufacturingSite(String manufacturingSite) {
		this.manufacturingSite = manufacturingSite;
	}
	public String getModel() {
		return model;
	}
	public void setModel(String model) {
		this.model = model;
	}
	public String getOemSerialNumber() {
		return oemSerialNumber;
	}
	public void setOemSerialNumber(String oemSerialNumber) {
		this.oemSerialNumber = oemSerialNumber;
	}
	public String getOrder() {
		return order;
	}
	public void setOrder(String order) {
		this.order = order;
	}
	public String getOrderType() {
		return orderType;
	}
	public void setOrderType(String orderType) {
		this.orderType = orderType;
	}
	public String getPoSource() {
		return poSource;
	}
	public void setPoSource(String poSource) {
		this.poSource = poSource;
	}
	public String getPvcCode() {
		return pvcCode;
	}
	public void setPvcCode(String pvcCode) {
		this.pvcCode = pvcCode;
	}
	public String getPassthruItemSequence() {
		return passthruItemSequence;
	}
	public void setPassthruItemSequence(String passthruItemSequence) {
		this.passthruItemSequence = passthruItemSequence;
	}
	public String getPassthruCompany() {
		return passthruCompany;
	}
	public void setPassthruCompany(String passthruCompany) {
		this.passthruCompany = passthruCompany;
	}
	public String getPassthruCreditMemo() {
		return passthruCreditMemo;
	}
	public void setPassthruCreditMemo(String passthruCreditMemo) {
		this.passthruCreditMemo = passthruCreditMemo;
	}
	public String getPassthruOrderType() {
		return passthruOrderType;
	}
	public void setPassthruOrderType(String passthruOrderType) {
		this.passthruOrderType = passthruOrderType;
	}
	public String getPendingAItem() {
		return pendingAItem;
	}
	public void setPendingAItem(String pendingAItem) {
		this.pendingAItem = pendingAItem;
	}
	public String getProductCode() {
		return productCode;
	}
	public void setProductCode(String productCode) {
		this.productCode = productCode;
	}
	public String getProductionFGWarehouse() {
		return productionFGWarehouse;
	}
	public void setProductionFGWarehouse(String productionFGWarehouse) {
		this.productionFGWarehouse = productionFGWarehouse;
	}
	public String getProductionWarehouse() {
		return productionWarehouse;
	}
	public void setProductionWarehouse(String productionWarehouse) {
		this.productionWarehouse = productionWarehouse;
	}
	public String getRequestingFGWarehouse() {
		return requestingFGWarehouse;
	}
	public void setRequestingFGWarehouse(String requestingFGWarehouse) {
		this.requestingFGWarehouse = requestingFGWarehouse;
	}
	public String getReservation() {
		return reservation;
	}
	public void setReservation(String reservation) {
		this.reservation = reservation;
	}
	public String getReserveId() {
		return reserveId;
	}
	public void setReserveId(String reserveId) {
		this.reserveId = reserveId;
	}
	public String getSsoIdentifier() {
		return ssoIdentifier;
	}
	public void setSsoIdentifier(String ssoIdentifier) {
		this.ssoIdentifier = ssoIdentifier;
	}
	public String getSalesChangeCompany() {
		return salesChangeCompany;
	}
	public void setSalesChangeCompany(String salesChangeCompany) {
		this.salesChangeCompany = salesChangeCompany;
	}
	public String getSalesChangeLineItemSequence() {
		return salesChangeLineItemSequence;
	}
	public void setSalesChangeLineItemSequence(String salesChangeLineItemSequence) {
		this.salesChangeLineItemSequence = salesChangeLineItemSequence;
	}
	public String getSalesChangeOrderType() {
		return salesChangeOrderType;
	}
	public void setSalesChangeOrderType(String salesChangeOrderType) {
		this.salesChangeOrderType = salesChangeOrderType;
	}
	public String getSalesChangeQuote() {
		return salesChangeQuote;
	}
	public void setSalesChangeQuote(String salesChangeQuote) {
		this.salesChangeQuote = salesChangeQuote;
	}
	public String getScheduledShipDate() {
		return scheduledShipDate;
	}
	public void setScheduledShipDate(String scheduledShipDate) {
		this.scheduledShipDate = scheduledShipDate;
	}
	public String getSerialNumber() {
		return serialNumber;
	}
	public void setSerialNumber(String serialNumber) {
		this.serialNumber = serialNumber;
	}
	public String getShipInPlace() {
		return shipInPlace;
	}
	public void setShipInPlace(String shipInPlace) {
		this.shipInPlace = shipInPlace;
	}
	public String getSpecialOptionWorksheet() {
		return specialOptionWorksheet;
	}
	public void setSpecialOptionWorksheet(String specialOptionWorksheet) {
		this.specialOptionWorksheet = specialOptionWorksheet;
	}
	public String getSpecialPaint() {
		return specialPaint;
	}
	public void setSpecialPaint(String specialPaint) {
		this.specialPaint = specialPaint;
	}
	public String getStartDate() {
		return startDate;
	}
	public void setStartDate(String startDate) {
		this.startDate = startDate;
	}
	public String getUserProfile() {
		return userProfile;
	}
	public void setUserProfile(String userProfile) {
		this.userProfile = userProfile;
	}
	public String getVehicleId() {
		return vehicleId;
	}
	public void setVehicleId(String vehicleId) {
		this.vehicleId = vehicleId;
	}
	public String getWeight() {
		return weight;
	}
	public void setWeight(String weight) {
		this.weight = weight;
	}
	public String getWipLocation() {
		return wipLocation;
	}
	public void setWipLocation(String wipLocation) {
		this.wipLocation = wipLocation;
	}
	public String getAlph15AFuture() {
		return alph15AFuture;
	}
	public void setAlph15AFuture(String alph15aFuture) {
		alph15AFuture = alph15aFuture;
	}
	public String getMeChangeDate() {
		return meChangeDate;
	}
	public void setMeChangeDate(String meChangeDate) {
		this.meChangeDate = meChangeDate;
	}
	public String getMeChangeProgram() {
		return meChangeProgram;
	}
	public void setMeChangeProgram(String meChangeProgram) {
		this.meChangeProgram = meChangeProgram;
	}
	public String getMeChangeTime() {
		return meChangeTime;
	}
	public void setMeChangeTime(String meChangeTime) {
		this.meChangeTime = meChangeTime;
	}
	public String getMeChangeUser() {
		return meChangeUser;
	}
	public void setMeChangeUser(String meChangeUser) {
		this.meChangeUser = meChangeUser;
	}
	public String getMeCreateDate() {
		return meCreateDate;
	}
	public void setMeCreateDate(String meCreateDate) {
		this.meCreateDate = meCreateDate;
	}
	public String getMeCreateProgram() {
		return meCreateProgram;
	}
	public void setMeCreateProgram(String meCreateProgram) {
		this.meCreateProgram = meCreateProgram;
	}
	public String getMeCreateTime() {
		return meCreateTime;
	}
	public void setMeCreateTime(String meCreateTime) {
		this.meCreateTime = meCreateTime;
	}
	public String getMeCreateUser() {
		return meCreateUser;
	}
	public void setMeCreateUser(String meCreateUser) {
		this.meCreateUser = meCreateUser;
	}
	public String getCustomerAvailableToShipDate() {
		return customerAvailableToShipDate;
	}
	public void setCustomerAvailableToShipDate(String customerAvailableToShipDate) {
		this.customerAvailableToShipDate = customerAvailableToShipDate;
	}
	public String getMePVCCode() {
		return mePVCCode;
	}
	public void setMePVCCode(String mePVCCode) {
		this.mePVCCode = mePVCCode;
	}
	public String getSalesChangeReason() {
		return salesChangeReason;
	}
	public void setSalesChangeReason(String salesChangeReason) {
		this.salesChangeReason = salesChangeReason;
	}
	public String getTrialATPDate() {
		return trialATPDate;
	}
	public void setTrialATPDate(String trialATPDate) {
		this.trialATPDate = trialATPDate;
	}
	public String getTrialDueDate() {
		return trialDueDate;
	}
	public void setTrialDueDate(String trialDueDate) {
		this.trialDueDate = trialDueDate;
	}
	public String getTrialSequence() {
		return trialSequence;
	}
	public void setTrialSequence(String trialSequence) {
		this.trialSequence = trialSequence;
	}
	public String getTrialStartDate() {
		return trialStartDate;
	}
	public void setTrialStartDate(String trialStartDate) {
		this.trialStartDate = trialStartDate;
	}
	public String getAccountManager() {
		return accountManager;
	}
	public void setAccountManager(String accountManager) {
		this.accountManager = accountManager;
	}
	public String getAddressLine1() {
		return addressLine1;
	}
	public void setAddressLine1(String addressLine1) {
		this.addressLine1 = addressLine1;
	}
	public String getAddressLine2() {
		return addressLine2;
	}
	public void setAddressLine2(String addressLine2) {
		this.addressLine2 = addressLine2;
	}
	public String getAssetReleaseNumber() {
		return assetReleaseNumber;
	}
	public void setAssetReleaseNumber(String assetReleaseNumber) {
		this.assetReleaseNumber = assetReleaseNumber;
	}
	public String getAvailable() {
		return available;
	}
	public void setAvailable(String available) {
		this.available = available;
	}
	public String getAxleConfiguration() {
		return axleConfiguration;
	}
	public void setAxleConfiguration(String axleConfiguration) {
		this.axleConfiguration = axleConfiguration;
	}
	public String getBuyFromVendor() {
		return buyFromVendor;
	}
	public void setBuyFromVendor(String buyFromVendor) {
		this.buyFromVendor = buyFromVendor;
	}
	public String getCompanyContact() {
		return companyContact;
	}
	public void setCompanyContact(String companyContact) {
		this.companyContact = companyContact;
	}
	public String getCondition() {
		return condition;
	}
	public void setCondition(String condition) {
		this.condition = condition;
	}
	public String getCounty() {
		return county;
	}
	public void setCounty(String county) {
		this.county = county;
	}
	public String getCurrency() {
		return currency;
	}
	public void setCurrency(String currency) {
		this.currency = currency;
	}
	public String getCurrentCity() {
		return currentCity;
	}
	public void setCurrentCity(String currentCity) {
		this.currentCity = currentCity;
	}
	public String getCurrentState() {
		return currentState;
	}
	public void setCurrentState(String currentState) {
		this.currentState = currentState;
	}
	public String getCustomer() {
		return customer;
	}
	public void setCustomer(String customer) {
		this.customer = customer;
	}
	public String getCustomerEquipmentNumber() {
		return customerEquipmentNumber;
	}
	public void setCustomerEquipmentNumber(String customerEquipmentNumber) {
		this.customerEquipmentNumber = customerEquipmentNumber;
	}
	public String getDrive() {
		return drive;
	}
	public void setDrive(String drive) {
		this.drive = drive;
	}
	public String getDriveClass() {
		return driveClass;
	}
	public void setDriveClass(String driveClass) {
		this.driveClass = driveClass;
	}
	public String getDriveCode() {
		return driveCode;
	}
	public void setDriveCode(String driveCode) {
		this.driveCode = driveCode;
	}
	public String getEqsOEMSerialNumber() {
		return eqsOEMSerialNumber;
	}
	public void setEqsOEMSerialNumber(String eqsOEMSerialNumber) {
		this.eqsOEMSerialNumber = eqsOEMSerialNumber;
	}
	public String getEqsHoldingLine() {
		return eqsHoldingLine;
	}
	public void setEqsHoldingLine(String eqsHoldingLine) {
		this.eqsHoldingLine = eqsHoldingLine;
	}
	public String getEqsManufacturingCode1() {
		return eqsManufacturingCode1;
	}
	public void setEqsManufacturingCode1(String eqsManufacturingCode1) {
		this.eqsManufacturingCode1 = eqsManufacturingCode1;
	}
	public String getEqsManufacturingCode2() {
		return eqsManufacturingCode2;
	}
	public void setEqsManufacturingCode2(String eqsManufacturingCode2) {
		this.eqsManufacturingCode2 = eqsManufacturingCode2;
	}
	public String getFairMarketValue() {
		return fairMarketValue;
	}
	public void setFairMarketValue(String fairMarketValue) {
		this.fairMarketValue = fairMarketValue;
	}
	public String getFaxNumber() {
		return faxNumber;
	}
	public void setFaxNumber(String faxNumber) {
		this.faxNumber = faxNumber;
	}
	public String getFuelType() {
		return fuelType;
	}
	public void setFuelType(String fuelType) {
		this.fuelType = fuelType;
	}
	public String getFuelType2() {
		return fuelType2;
	}
	public void setFuelType2(String fuelType2) {
		this.fuelType2 = fuelType2;
	}
	public String getFuelTypeClass() {
		return fuelTypeClass;
	}
	public void setFuelTypeClass(String fuelTypeClass) {
		this.fuelTypeClass = fuelTypeClass;
	}
	public String getHours() {
		return hours;
	}
	public void setHours(String hours) {
		this.hours = hours;
	}
	public String getItem() {
		return item;
	}
	public void setItem(String item) {
		this.item = item;
	}
	public String getLevel1Price() {
		return level1Price;
	}
	public void setLevel1Price(String level1Price) {
		this.level1Price = level1Price;
	}
	public String getLevel2Price() {
		return level2Price;
	}
	public void setLevel2Price(String level2Price) {
		this.level2Price = level2Price;
	}
	public String getLevel3Price() {
		return level3Price;
	}
	public void setLevel3Price(String level3Price) {
		this.level3Price = level3Price;
	}
	public String getMsoReceipt() {
		return msoReceipt;
	}
	public void setMsoReceipt(String msoReceipt) {
		this.msoReceipt = msoReceipt;
	}
	public String getPkManufacturer() {
		return pkManufacturer;
	}
	public void setPkManufacturer(String pkManufacturer) {
		this.pkManufacturer = pkManufacturer;
	}
	public String getModel2() {
		return model2;
	}
	public void setModel2(String model2) {
		this.model2 = model2;
	}
	public String getOptions() {
		return options;
	}
	public void setOptions(String options) {
		this.options = options;
	}
	public String getOrder2() {
		return order2;
	}
	public void setOrder2(String order2) {
		this.order2 = order2;
	}
	public String getOriginDate() {
		return originDate;
	}
	public void setOriginDate(String originDate) {
		this.originDate = originDate;
	}
	public String getOriginalCityLocation() {
		return originalCityLocation;
	}
	public void setOriginalCityLocation(String originalCityLocation) {
		this.originalCityLocation = originalCityLocation;
	}
	public String getOriginalStateLocation() {
		return originalStateLocation;
	}
	public void setOriginalStateLocation(String originalStateLocation) {
		this.originalStateLocation = originalStateLocation;
	}
	public String getPackageAuthorization() {
		return packageAuthorization;
	}
	public void setPackageAuthorization(String packageAuthorization) {
		this.packageAuthorization = packageAuthorization;
	}
	public String getPackageName() {
		return packageName;
	}
	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getPlatformHeight() {
		return platformHeight;
	}
	public void setPlatformHeight(String platformHeight) {
		this.platformHeight = platformHeight;
	}
	public String getProcessed() {
		return processed;
	}
	public void setProcessed(String processed) {
		this.processed = processed;
	}
	public String getPurchasingWarehouse() {
		return purchasingWarehouse;
	}
	public void setPurchasingWarehouse(String purchasingWarehouse) {
		this.purchasingWarehouse = purchasingWarehouse;
	}
	public String getQuotedPrice() {
		return quotedPrice;
	}
	public void setQuotedPrice(String quotedPrice) {
		this.quotedPrice = quotedPrice;
	}
	public String getReceiptDate() {
		return receiptDate;
	}
	public void setReceiptDate(String receiptDate) {
		this.receiptDate = receiptDate;
	}
	public String getSsoId() {
		return ssoId;
	}
	public void setSsoId(String ssoId) {
		this.ssoId = ssoId;
	}
	public String getSalesDiscount() {
		return salesDiscount;
	}
	public void setSalesDiscount(String salesDiscount) {
		this.salesDiscount = salesDiscount;
	}
	public String getSalesRepresentative() {
		return salesRepresentative;
	}
	public void setSalesRepresentative(String salesRepresentative) {
		this.salesRepresentative = salesRepresentative;
	}
	public String getSeller() {
		return seller;
	}
	public void setSeller(String seller) {
		this.seller = seller;
	}
	public String getShipTo() {
		return shipTo;
	}
	public void setShipTo(String shipTo) {
		this.shipTo = shipTo;
	}
	public String getTrackingNumber() {
		return trackingNumber;
	}
	public void setTrackingNumber(String trackingNumber) {
		this.trackingNumber = trackingNumber;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getType2() {
		return type2;
	}
	public void setType2(String type2) {
		this.type2 = type2;
	}
	public String getTypeClass() {
		return typeClass;
	}
	public void setTypeClass(String typeClass) {
		this.typeClass = typeClass;
	}
	public String getUsedEquipmentWarehouse() {
		return usedEquipmentWarehouse;
	}
	public void setUsedEquipmentWarehouse(String usedEquipmentWarehouse) {
		this.usedEquipmentWarehouse = usedEquipmentWarehouse;
	}
	public String getVehicleId2() {
		return vehicleId2;
	}
	public void setVehicleId2(String vehicleId2) {
		this.vehicleId2 = vehicleId2;
	}
	public String getVerifiedLocation() {
		return verifiedLocation;
	}
	public void setVerifiedLocation(String verifiedLocation) {
		this.verifiedLocation = verifiedLocation;
	}
	public String getYear() {
		return year;
	}
	public void setYear(String year) {
		this.year = year;
	}
	public String getAddress1() {
		return address1;
	}
	public void setAddress1(String address1) {
		this.address1 = address1;
	}
	public String getAddress2() {
		return address2;
	}
	public void setAddress2(String address2) {
		this.address2 = address2;
	}
	public String getAddress3() {
		return address3;
	}
	public void setAddress3(String address3) {
		this.address3 = address3;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getComCustomerNumber() {
		return comCustomerNumber;
	}
	public void setComCustomerNumber(String comCustomerNumber) {
		this.comCustomerNumber = comCustomerNumber;
	}
	public String getComShipToNumber() {
		return comShipToNumber;
	}
	public void setComShipToNumber(String comShipToNumber) {
		this.comShipToNumber = comShipToNumber;
	}
	public String getCountryCode() {
		return countryCode;
	}
	public void setCountryCode(String countryCode) {
		this.countryCode = countryCode;
	}
	public String getOwChangeDate() {
		return owChangeDate;
	}
	public void setOwChangeDate(String owChangeDate) {
		this.owChangeDate = owChangeDate;
	}
	public String getOwChangeTime() {
		return owChangeTime;
	}
	public void setOwChangeTime(String owChangeTime) {
		this.owChangeTime = owChangeTime;
	}
	public String getOwChangedByProgram() {
		return owChangedByProgram;
	}
	public void setOwChangedByProgram(String owChangedByProgram) {
		this.owChangedByProgram = owChangedByProgram;
	}
	public String getOwChangedByUser() {
		return owChangedByUser;
	}
	public void setOwChangedByUser(String owChangedByUser) {
		this.owChangedByUser = owChangedByUser;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getFax() {
		return fax;
	}
	public void setFax(String fax) {
		this.fax = fax;
	}
	public String getOwManufacturer() {
		return owManufacturer;
	}
	public void setOwManufacturer(String owManufacturer) {
		this.owManufacturer = owManufacturer;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getOwnerShipDate() {
		return ownerShipDate;
	}
	public void setOwnerShipDate(String ownerShipDate) {
		this.ownerShipDate = ownerShipDate;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public String getState() {
		return state;
	}
	public void setState(String state) {
		this.state = state;
	}
	public String getZipCode() {
		return zipCode;
	}
	public void setZipCode(String zipCode) {
		this.zipCode = zipCode;
	}
	public String getAcctDisplay() {
		return acctDisplay;
	}
	public void setAcctDisplay(String acctDisplay) {
		this.acctDisplay = acctDisplay;
	}
	public String getAcctDisplayOrder() {
		return acctDisplayOrder;
	}
	public void setAcctDisplayOrder(String acctDisplayOrder) {
		this.acctDisplayOrder = acctDisplayOrder;
	}
	public String getPmActive() {
		return pmActive;
	}
	public void setPmActive(String pmActive) {
		this.pmActive = pmActive;
	}
	public String getForecastProduct() {
		return forecastProduct;
	}
	public void setForecastProduct(String forecastProduct) {
		this.forecastProduct = forecastProduct;
	}
	public String getVinOrPinRequired() {
		return vinOrPinRequired;
	}
	public void setVinOrPinRequired(String vinOrPinRequired) {
		this.vinOrPinRequired = vinOrPinRequired;
	}
	public String getMilitaryProduct() {
		return militaryProduct;
	}
	public void setMilitaryProduct(String militaryProduct) {
		this.militaryProduct = militaryProduct;
	}
	public String getItemClass() {
		return itemClass;
	}
	public void setItemClass(String itemClass) {
		this.itemClass = itemClass;
	}
	public String getForecastGroupProduct() {
		return forecastGroupProduct;
	}
	public void setForecastGroupProduct(String forecastGroupProduct) {
		this.forecastGroupProduct = forecastGroupProduct;
	}
	public String getDpas() {
		return dpas;
	}
	public void setDpas(String dpas) {
		this.dpas = dpas;
	}
	public String getStabilityRatio() {
		return stabilityRatio;
	}
	public void setStabilityRatio(String stabilityRatio) {
		this.stabilityRatio = stabilityRatio;
	}
	public String getJpcsConfigurator() {
		return jpcsConfigurator;
	}
	public void setJpcsConfigurator(String jpcsConfigurator) {
		this.jpcsConfigurator = jpcsConfigurator;
	}
	public String getCatsnPrefix() {
		return catsnPrefix;
	}
	public void setCatsnPrefix(String catsnPrefix) {
		this.catsnPrefix = catsnPrefix;
	}
	public String getMfgBrandName() {
		return mfgBrandName;
	}
	public void setMfgBrandName(String mfgBrandName) {
		this.mfgBrandName = mfgBrandName;
	}
	public String getAusMarkup() {
		return ausMarkup;
	}
	public void setAusMarkup(String ausMarkup) {
		this.ausMarkup = ausMarkup;
	}
	public String getBaseDiscount() {
		return baseDiscount;
	}
	public void setBaseDiscount(String baseDiscount) {
		this.baseDiscount = baseDiscount;
	}
	public String getPmWeight() {
		return pmWeight;
	}
	public void setPmWeight(String pmWeight) {
		this.pmWeight = pmWeight;
	}
	public String getPmCompany() {
		return pmCompany;
	}
	public void setPmCompany(String pmCompany) {
		this.pmCompany = pmCompany;
	}
	public String getForecastEntry() {
		return forecastEntry;
	}
	public void setForecastEntry(String forecastEntry) {
		this.forecastEntry = forecastEntry;
	}
	public String getForecastEntryOrder() {
		return forecastEntryOrder;
	}
	public void setForecastEntryOrder(String forecastEntryOrder) {
		this.forecastEntryOrder = forecastEntryOrder;
	}
	public String getMcoPrint() {
		return mcoPrint;
	}
	public void setMcoPrint(String mcoPrint) {
		this.mcoPrint = mcoPrint;
	}
	public String getMotorFreight() {
		return motorFreight;
	}
	public void setMotorFreight(String motorFreight) {
		this.motorFreight = motorFreight;
	}
	public String getMotorFreightId() {
		return motorFreightId;
	}
	public void setMotorFreightId(String motorFreightId) {
		this.motorFreightId = motorFreightId;
	}
	public String getParentItem() {
		return parentItem;
	}
	public void setParentItem(String parentItem) {
		this.parentItem = parentItem;
	}
	public String getProductDate() {
		return productDate;
	}
	public void setProductDate(String productDate) {
		this.productDate = productDate;
	}
	public String getPmDescription() {
		return pmDescription;
	}
	public void setPmDescription(String pmDescription) {
		this.pmDescription = pmDescription;
	}
	public String getFamilyCode() {
		return familyCode;
	}
	public void setFamilyCode(String familyCode) {
		this.familyCode = familyCode;
	}
	public String getLineCode() {
		return lineCode;
	}
	public void setLineCode(String lineCode) {
		this.lineCode = lineCode;
	}
	public String getSalesGroup() {
		return salesGroup;
	}
	public void setSalesGroup(String salesGroup) {
		this.salesGroup = salesGroup;
	}
	public String getServiceWhse() {
		return serviceWhse;
	}
	public void setServiceWhse(String serviceWhse) {
		this.serviceWhse = serviceWhse;
	}
	public String getTransportWheels() {
		return transportWheels;
	}
	public void setTransportWheels(String transportWheels) {
		this.transportWheels = transportWheels;
	}
	public String getUkMarkup() {
		return ukMarkup;
	}
	public void setUkMarkup(String ukMarkup) {
		this.ukMarkup = ukMarkup;
	}
	public String getSuspended() {
		return suspended;
	}
	public void setSuspended(String suspended) {
		this.suspended = suspended;
	}
	public String getPfActive() {
		return pfActive;
	}
	public void setPfActive(String pfActive) {
		this.pfActive = pfActive;
	}
	public String getConsignmentWhse() {
		return consignmentWhse;
	}
	public void setConsignmentWhse(String consignmentWhse) {
		this.consignmentWhse = consignmentWhse;
	}
	public String getPfDescription() {
		return pfDescription;
	}
	public void setPfDescription(String pfDescription) {
		this.pfDescription = pfDescription;
	}
	public String getWarrantyClaims() {
		return warrantyClaims;
	}
	public void setWarrantyClaims(String warrantyClaims) {
		this.warrantyClaims = warrantyClaims;
	}
	public String getActiveCode() {
		return activeCode;
	}
	public void setActiveCode(String activeCode) {
		this.activeCode = activeCode;
	}
	public String getBuildDate() {
		return buildDate;
	}
	public void setBuildDate(String buildDate) {
		this.buildDate = buildDate;
	}
	public String getW3Description() {
		return w3Description;
	}
	public void setW3Description(String w3Description) {
		this.w3Description = w3Description;
	}
	public String getEndOfWarrantyDate() {
		return endOfWarrantyDate;
	}
	public void setEndOfWarrantyDate(String endOfWarrantyDate) {
		this.endOfWarrantyDate = endOfWarrantyDate;
	}
	public String getExtLaborEOWDate() {
		return extLaborEOWDate;
	}
	public void setExtLaborEOWDate(String extLaborEOWDate) {
		this.extLaborEOWDate = extLaborEOWDate;
	}
	public String getExtPartsEOWDate() {
		return extPartsEOWDate;
	}
	public void setExtPartsEOWDate(String extPartsEOWDate) {
		this.extPartsEOWDate = extPartsEOWDate;
	}
	public String getExtPowertrainEOWDate() {
		return extPowertrainEOWDate;
	}
	public void setExtPowertrainEOWDate(String extPowertrainEOWDate) {
		this.extPowertrainEOWDate = extPowertrainEOWDate;
	}
	public String getW3Hours() {
		return w3Hours;
	}
	public void setW3Hours(String w3Hours) {
		this.w3Hours = w3Hours;
	}
	public String getInsLaborEOWDate() {
		return insLaborEOWDate;
	}
	public void setInsLaborEOWDate(String insLaborEOWDate) {
		this.insLaborEOWDate = insLaborEOWDate;
	}
	public String getInsPartsEOWDate() {
		return insPartsEOWDate;
	}
	public void setInsPartsEOWDate(String insPartsEOWDate) {
		this.insPartsEOWDate = insPartsEOWDate;
	}
	public String getInsPowertrainEOWDate() {
		return insPowertrainEOWDate;
	}
	public void setInsPowertrainEOWDate(String insPowertrainEOWDate) {
		this.insPowertrainEOWDate = insPowertrainEOWDate;
	}
	public String getLastWarrantyDate() {
		return lastWarrantyDate;
	}
	public void setLastWarrantyDate(String lastWarrantyDate) {
		this.lastWarrantyDate = lastWarrantyDate;
	}
	public String getMachCertificationDate() {
		return machCertificationDate;
	}
	public void setMachCertificationDate(String machCertificationDate) {
		this.machCertificationDate = machCertificationDate;
	}
	public String getMachineTrackingNumber() {
		return machineTrackingNumber;
	}
	public void setMachineTrackingNumber(String machineTrackingNumber) {
		this.machineTrackingNumber = machineTrackingNumber;
	}
	public String getNewMachineInspectionDate() {
		return newMachineInspectionDate;
	}
	public void setNewMachineInspectionDate(String newMachineInspectionDate) {
		this.newMachineInspectionDate = newMachineInspectionDate;
	}
	public String getW3ProductCode() {
		return w3ProductCode;
	}
	public void setW3ProductCode(String w3ProductCode) {
		this.w3ProductCode = w3ProductCode;
	}
	public String getRetrofitAmtLessThan90DayTotal() {
		return retrofitAmtLessThan90DayTotal;
	}
	public void setRetrofitAmtLessThan90DayTotal(String retrofitAmtLessThan90DayTotal) {
		this.retrofitAmtLessThan90DayTotal = retrofitAmtLessThan90DayTotal;
	}
	public String getRetrofitAmtMoreThan90DayTotal() {
		return retrofitAmtMoreThan90DayTotal;
	}
	public void setRetrofitAmtMoreThan90DayTotal(String retrofitAmtMoreThan90DayTotal) {
		this.retrofitAmtMoreThan90DayTotal = retrofitAmtMoreThan90DayTotal;
	}
	public String getRetrofitOccurances() {
		return retrofitOccurances;
	}
	public void setRetrofitOccurances(String retrofitOccurances) {
		this.retrofitOccurances = retrofitOccurances;
	}
	public String getRetrofitPercent() {
		return retrofitPercent;
	}
	public void setRetrofitPercent(String retrofitPercent) {
		this.retrofitPercent = retrofitPercent;
	}
	public String getSicCode() {
		return sicCode;
	}
	public void setSicCode(String sicCode) {
		this.sicCode = sicCode;
	}
	public String getServiceOrInspectionDate1() {
		return serviceOrInspectionDate1;
	}
	public void setServiceOrInspectionDate1(String serviceOrInspectionDate1) {
		this.serviceOrInspectionDate1 = serviceOrInspectionDate1;
	}
	public String getServiceOrInspectionDate2() {
		return serviceOrInspectionDate2;
	}
	public void setServiceOrInspectionDate2(String serviceOrInspectionDate2) {
		this.serviceOrInspectionDate2 = serviceOrInspectionDate2;
	}
	public String getServiceOrInspectionDate3() {
		return serviceOrInspectionDate3;
	}
	public void setServiceOrInspectionDate3(String serviceOrInspectionDate3) {
		this.serviceOrInspectionDate3 = serviceOrInspectionDate3;
	}
	public String getServiceOrInspectionDate4() {
		return serviceOrInspectionDate4;
	}
	public void setServiceOrInspectionDate4(String serviceOrInspectionDate4) {
		this.serviceOrInspectionDate4 = serviceOrInspectionDate4;
	}
	public String getStdLaborEOWDate() {
		return stdLaborEOWDate;
	}
	public void setStdLaborEOWDate(String stdLaborEOWDate) {
		this.stdLaborEOWDate = stdLaborEOWDate;
	}
	public String getStdPartsEOWDate() {
		return stdPartsEOWDate;
	}
	public void setStdPartsEOWDate(String stdPartsEOWDate) {
		this.stdPartsEOWDate = stdPartsEOWDate;
	}
	public String getStdPowertrainEOWDate() {
		return stdPowertrainEOWDate;
	}
	public void setStdPowertrainEOWDate(String stdPowertrainEOWDate) {
		this.stdPowertrainEOWDate = stdPowertrainEOWDate;
	}
	public String getThirdPartyInsurerFlag() {
		return thirdPartyInsurerFlag;
	}
	public void setThirdPartyInsurerFlag(String thirdPartyInsurerFlag) {
		this.thirdPartyInsurerFlag = thirdPartyInsurerFlag;
	}
	public String getTravelCapHours() {
		return travelCapHours;
	}
	public void setTravelCapHours(String travelCapHours) {
		this.travelCapHours = travelCapHours;
	}
	public String getWarSequenceNumber() {
		return warSequenceNumber;
	}
	public void setWarSequenceNumber(String warSequenceNumber) {
		this.warSequenceNumber = warSequenceNumber;
	}
	public String getWarrantyAmtLessThan90DayTotal() {
		return warrantyAmtLessThan90DayTotal;
	}
	public void setWarrantyAmtLessThan90DayTotal(String warrantyAmtLessThan90DayTotal) {
		this.warrantyAmtLessThan90DayTotal = warrantyAmtLessThan90DayTotal;
	}
	public String getWarrantyAmtMoreThan90DayTotal() {
		return warrantyAmtMoreThan90DayTotal;
	}
	public void setWarrantyAmtMoreThan90DayTotal(String warrantyAmtMoreThan90DayTotal) {
		this.warrantyAmtMoreThan90DayTotal = warrantyAmtMoreThan90DayTotal;
	}
	public String getWarrantyAmtClaimed() {
		return warrantyAmtClaimed;
	}
	public void setWarrantyAmtClaimed(String warrantyAmtClaimed) {
		this.warrantyAmtClaimed = warrantyAmtClaimed;
	}
	public String getWarrantyAmtLabor() {
		return warrantyAmtLabor;
	}
	public void setWarrantyAmtLabor(String warrantyAmtLabor) {
		this.warrantyAmtLabor = warrantyAmtLabor;
	}
	public String getWarrantyAmtOther() {
		return warrantyAmtOther;
	}
	public void setWarrantyAmtOther(String warrantyAmtOther) {
		this.warrantyAmtOther = warrantyAmtOther;
	}
	public String getWarrantyAmtParts() {
		return warrantyAmtParts;
	}
	public void setWarrantyAmtParts(String warrantyAmtParts) {
		this.warrantyAmtParts = warrantyAmtParts;
	}
	public String getWarrantyAmtTravel() {
		return warrantyAmtTravel;
	}
	public void setWarrantyAmtTravel(String warrantyAmtTravel) {
		this.warrantyAmtTravel = warrantyAmtTravel;
	}
	public String getWarrantyOccourances() {
		return warrantyOccourances;
	}
	public void setWarrantyOccourances(String warrantyOccourances) {
		this.warrantyOccourances = warrantyOccourances;
	}
	public String getWarrantyPercent() {
		return warrantyPercent;
	}
	public void setWarrantyPercent(String warrantyPercent) {
		this.warrantyPercent = warrantyPercent;
	}
	public String getWarrantyStartDate() {
		return warrantyStartDate;
	}
	public void setWarrantyStartDate(String warrantyStartDate) {
		this.warrantyStartDate = warrantyStartDate;
	}
	public String getModelYear() {
		return modelYear;
	}
	public void setModelYear(String modelYear) {
		this.modelYear = modelYear;
	}
	public List<MachineStatus> getPsrMachineStatus() {
		return psrMachineStatus;
	}
	public void setPsrMachineStatus(List<MachineStatus> psrMachineStatus) {
		this.psrMachineStatus = psrMachineStatus;
	}
	public List<MachineConfiguration> getaConfiguration() {
		return aConfiguration;
	}
	public void setaConfiguration(List<MachineConfiguration> aConfiguration) {
		this.aConfiguration = aConfiguration;
	}
	public List<MachinePaintConfiguration> getaPaintConfiguration() {
		return aPaintConfiguration;
	}
	public void setaPaintConfiguration(List<MachinePaintConfiguration> aPaintConfiguration) {
		this.aPaintConfiguration = aPaintConfiguration;
	}
	public List<MachineSafetyWarranty> getSafetyWarranty() {
		return safetyWarranty;
	}
	public void setSafetyWarranty(List<MachineSafetyWarranty> safetyWarranty) {
		this.safetyWarranty = safetyWarranty;
	}
	public List<ComponentSerial> getComponentSerial() {
		return componentSerial;
	}
	public void setComponentSerial(List<ComponentSerial> componentSerial) {
		this.componentSerial = componentSerial;
	}
	public String getCustomerAssetNumber() {
		return customerAssetNumber;
	}
	public void setCustomerAssetNumber(String customerAssetNumber) {
		this.customerAssetNumber = customerAssetNumber;
	}
	public String getSessionHandle() {
		return sessionHandle;
	}
	public void setSessionHandle(String sessionHandle) {
		this.sessionHandle = sessionHandle;
	}
	
}
