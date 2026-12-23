package com.jlg.gateway.wholegoods.dto.machineSpec;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class MachineSpec {

	@JsonProperty("@odata.type")
	String dataType;
	@JsonProperty("CreatedOn")
	String createdOn;
	@JsonProperty("ID")
	String id;
	@JsonProperty("LastModified")
	String lastModified;
	@JsonProperty("CabinetName")
	String cabinetName;
	@JsonProperty("ChangeStatus")
	String changeStatus;
	@JsonProperty("CheckOutStatus")
	String checkOutStatus;
	@JsonProperty("CheckoutState")
	String checkoutState;
	@JsonProperty("Comments")
	String comments;
	@JsonProperty("CreatedBy")
	String createdBy;
	@JsonProperty("Description")
	String description;
	@JsonProperty("DocTypeName")
	String docTypeName;
	@JsonProperty("FolderLocation")
	String folderLocation;
	@JsonProperty("FolderName")
	String folderName;
	@JsonProperty("GeneralStatus")
	GeneralStatus generalStatus;
	@JsonProperty("Identity")
	String identity;
	@JsonProperty("ModelNumber")
	String modelNumber;
	@JsonProperty("JedPublishFlag")
	String jedPublishFlag;
	@JsonProperty("Latest")
	boolean latest;
	@JsonProperty("LifeCycleTemplateName")
	String lifeCycleTemplateName;
	@JsonProperty("ModifiedBy")
	String modifiedBy;
	@JsonProperty("Name")
	String name;
	@JsonProperty("Number")
	String number;
	@JsonProperty("ObjectType")
	String objectType;
	@JsonProperty("Revision")
	String revision;
	@JsonProperty("ShareStatus")
	String shareStatus;
	@JsonProperty("State")
	State state;
	@JsonProperty("Title")
	String title;
	@JsonProperty("TypeIcon")
	TypeIcon typeIcon;
	@JsonProperty("Version")
	String version;
	@JsonProperty("VersionID")
	String versionID;
	@JsonProperty("WorkInProgressState")
	WorkInProgressState workInProgressState;
	@JsonProperty("MachineSpecClassification")
	MachineSpecClassification machineSpecClassification;
	@JsonProperty("NativeUnitSystem")
	NativeUnitSystem nativeUnitSystem;

	public String getDataType() {
		return dataType;
	}

	public void setDataType(String dataType) {
		this.dataType = dataType;
	}

	public String getCreatedOn() {
		return createdOn;
	}

	public void setCreatedOn(String createdOn) {
		this.createdOn = createdOn;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getLastModified() {
		return lastModified;
	}

	public void setLastModified(String lastModified) {
		this.lastModified = lastModified;
	}

	public String getCabinetName() {
		return cabinetName;
	}

	public void setCabinetName(String cabinetName) {
		this.cabinetName = cabinetName;
	}

	public String getChangeStatus() {
		return changeStatus;
	}

	public void setChangeStatus(String changeStatus) {
		this.changeStatus = changeStatus;
	}

	public String getCheckOutStatus() {
		return checkOutStatus;
	}

	public void setCheckOutStatus(String checkOutStatus) {
		this.checkOutStatus = checkOutStatus;
	}

	public String getCheckoutState() {
		return checkoutState;
	}

	public void setCheckoutState(String checkoutState) {
		this.checkoutState = checkoutState;
	}

	public String getComments() {
		return comments;
	}

	public void setComments(String comments) {
		this.comments = comments;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getDocTypeName() {
		return docTypeName;
	}

	public void setDocTypeName(String docTypeName) {
		this.docTypeName = docTypeName;
	}

	public String getFolderLocation() {
		return folderLocation;
	}

	public void setFolderLocation(String folderLocation) {
		this.folderLocation = folderLocation;
	}

	public String getFolderName() {
		return folderName;
	}

	public void setFolderName(String folderName) {
		this.folderName = folderName;
	}

	public GeneralStatus getGeneralStatus() {
		return generalStatus;
	}

	public void setGeneralStatus(GeneralStatus generalStatus) {
		this.generalStatus = generalStatus;
	}

	public String getIdentity() {
		return identity;
	}

	public void setIdentity(String identity) {
		this.identity = identity;
	}

	public String getJedPublishFlag() {
		return jedPublishFlag;
	}

	public void setJedPublishFlag(String jedPublishFlag) {
		this.jedPublishFlag = jedPublishFlag;
	}

	public boolean isLatest() {
		return latest;
	}

	public void setLatest(boolean latest) {
		this.latest = latest;
	}

	public String getLifeCycleTemplateName() {
		return lifeCycleTemplateName;
	}

	public void setLifeCycleTemplateName(String lifeCycleTemplateName) {
		this.lifeCycleTemplateName = lifeCycleTemplateName;
	}

	public String getModifiedBy() {
		return modifiedBy;
	}

	public void setModifiedBy(String modifiedBy) {
		this.modifiedBy = modifiedBy;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getNumber() {
		return number;
	}

	public void setNumber(String number) {
		this.number = number;
	}

	public String getObjectType() {
		return objectType;
	}

	public void setObjectType(String objectType) {
		this.objectType = objectType;
	}

	public String getRevision() {
		return revision;
	}

	public void setRevision(String revision) {
		this.revision = revision;
	}

	public String getShareStatus() {
		return shareStatus;
	}

	public void setShareStatus(String shareStatus) {
		this.shareStatus = shareStatus;
	}

	public State getState() {
		return state;
	}

	public void setState(State state) {
		this.state = state;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public TypeIcon getTypeIcon() {
		return typeIcon;
	}

	public void setTypeIcon(TypeIcon typeIcon) {
		this.typeIcon = typeIcon;
	}

	public String getVersion() {
		return version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public String getVersionID() {
		return versionID;
	}

	public void setVersionID(String versionID) {
		this.versionID = versionID;
	}

	public WorkInProgressState getWorkInProgressState() {
		return workInProgressState;
	}

	public void setWorkInProgressState(WorkInProgressState workInProgressState) {
		this.workInProgressState = workInProgressState;
	}

	public MachineSpecClassification getMachineSpecClassification() {
		return machineSpecClassification;
	}

	public void setMachineSpecClassification(MachineSpecClassification machineSpecClassification) {
		this.machineSpecClassification = machineSpecClassification;
	}

	public String getModelNumber() {
		return modelNumber;
	}

	public void setModelNumber(String modelNumber) {
		this.modelNumber = modelNumber;
	}

	public NativeUnitSystem getNativeUnitSystem() {
		return nativeUnitSystem;
	}

	public void setNativeUnitSystem(NativeUnitSystem nativeUnitSystem) {
		this.nativeUnitSystem = nativeUnitSystem;
	}
}
