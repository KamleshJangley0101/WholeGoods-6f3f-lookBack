package com.jlg.gateway.wholegoods.dto.knowledgeArticle;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.jlg.gateway.wholegoods.service.clients.SalesForceClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

@JsonIgnoreProperties(ignoreUnknown = true)
public class KaRecord {
    @JsonIgnore
    private KaAttribute attributes;
    private String id;
    private String knowledgeArticleId;
    private String publishStatus;
    private String language;
    private String createdDate;
    private String title;
    private String summary;
    private String articleNumber;
    private String sourceId;
    private String recordTypeId;
    private String assignmentDate;
    private String assignmentDueDate;
    private String machineFaultCodeDescription;
    private String machineFaultCode;
    private String possibleCauses;
    private String problemDescription;
    private String toolsNeededForResolution;
    private String beginningSerialNumber;
    private String endingSerialNumber;
    private String enginefaultCodeDescription;
    private String engineFaultCode;
    private String faultCodeEngineType;
    private String symptoms;
    private String model;
    private String section;
    private String productType;
    private String usefulDocuments;
    private String troubleshootingGuide;
    private String notes;
    private String lastModifiedDate;
    private boolean visibleInCsp;

    private static final Logger LOG = LoggerFactory.getLogger(KaRecord.class);

    public KaAttribute getAttributes() {
        return attributes;
    }

    public void setAttributes(KaAttribute attributes) {
        this.attributes = attributes;
    }

    @JsonProperty("id")
    public String getId() {
        return id;
    }

    @JsonProperty("Id")
    public void setId(String id) {
        this.id = id;
    }

    @JsonProperty("knowledgeArticleId")
    public String getKnowledgeArticleId() {
        return knowledgeArticleId;
    }

    @JsonProperty("KnowledgeArticleId")
    public void setKnowledgeArticleId(String knowledgeArticleId) {
        this.knowledgeArticleId = knowledgeArticleId;
    }

    @JsonProperty("publishStatus")
    public String getPublishStatus() {
        return publishStatus;
    }

    @JsonProperty("PublishStatus")
    public void setPublishStatus(String publishStatus) {
        this.publishStatus = publishStatus;
    }

    @JsonProperty("language")
    public String getLanguage() {
        return language;
    }

    @JsonProperty("Language")
    public void setLanguage(String language) {
        this.language = language;
    }

    @JsonProperty("createdDate")
    public String getCreatedDate() {
        return createdDate;
    }

    @JsonProperty("CreatedDate")
    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }

    @JsonProperty("title")
    public String getTitle() {
        return title;
    }

    @JsonProperty("Title")
    public void setTitle(String title) {
        this.title = title;
    }

    @JsonProperty("summary")
    public String getSummary() {
        return summary;
    }

    @JsonProperty("Summary")
    public void setSummary(String summary) {
        this.summary = summary;
    }

    @JsonProperty("articleNumber")
    public String getArticleNumber() {
        return articleNumber;
    }

    @JsonProperty("ArticleNumber")
    public void setArticleNumber(String articleNumber) {
        this.articleNumber = articleNumber;
    }

    @JsonProperty("sourceId")
    public String getSourceId() {
        return sourceId;
    }

    @JsonProperty("SourceId")
    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    @JsonProperty("recordTypeId")
    public String getRecordTypeId() {
        return recordTypeId;
    }

    @JsonProperty("RecordTypeId")
    public void setRecordTypeId(String recordTypeId) {
        this.recordTypeId = recordTypeId;
    }

    @JsonProperty("assignmentDate")
    public String getAssignmentDate() {
        return assignmentDate;
    }

    @JsonProperty("AssignmentDate")
    public void setAssignmentDate(String assignmentDate) {
        this.assignmentDate = assignmentDate;
    }

    @JsonProperty("assignmentDueDate")
    public String getAssignmentDueDate() {
        return assignmentDueDate;
    }

    @JsonProperty("AssignmentDueDate")
    public void setAssignmentDueDate(String assignmentDueDate) {
        this.assignmentDueDate = assignmentDueDate;
    }

    @JsonProperty("machineFaultCodeDescription")
    public String getMachineFaultCodeDescription() {
        return machineFaultCodeDescription;
    }

    @JsonProperty("Machine_Fault_Code_Description__c")
    public void setMachineFaultCodeDescription(String machineFaultCodeDescription) {
        this.machineFaultCodeDescription = machineFaultCodeDescription;
    }

    @JsonProperty("machineFaultCode")
    public String getMachineFaultCode() {
        return machineFaultCode;
    }

    @JsonProperty("Machine_Fault_Code__c")
    public void setMachineFaultCode(String machineFaultCode) {
        this.machineFaultCode = machineFaultCode;
    }

    @JsonProperty("possibleCauses")
    public String getPossibleCauses() {
        return possibleCauses;
    }

    @JsonProperty("Possible_Causes__c")
    public void setPossibleCauses(String possibleCauses) {
        this.possibleCauses = possibleCauses;
    }

    @JsonProperty("problemDescription")
    public String getProblemDescription() {
        return problemDescription;
    }

    @JsonProperty("Problem_Description__c")
    public void setProblemDescription(String problemDescription) {
        this.problemDescription = problemDescription;
    }

    @JsonProperty("toolsNeededForResolution")
    public String getToolsNeededForResolution() {
        return toolsNeededForResolution;
    }

    @JsonProperty("Tools_Needed_for_Resolution__c")
    public void setToolsNeededForResolution(String toolsNeededForResolution) {
        this.toolsNeededForResolution = toolsNeededForResolution;
    }

    @JsonProperty("beginningSerialNumber")
    public String getBeginningSerialNumber() {
        return beginningSerialNumber;
    }

    @JsonProperty("Beginning_Serial_Number__c")
    public void setBeginningSerialNumber(String beginningSerialNumber) {
        this.beginningSerialNumber = beginningSerialNumber;
    }

    @JsonProperty("endingSerialNumber")
    public String getEndingSerialNumber() {
        return endingSerialNumber;
    }

    @JsonProperty("Ending_Serial_Number__c")
    public void setEndingSerialNumber(String endingSerialNumber) {
        this.endingSerialNumber = endingSerialNumber;
    }

    @JsonProperty("enginefaultCodeDescription")
    public String getEnginefaultCodeDescription() {
        return enginefaultCodeDescription;
    }

    @JsonProperty("Engine_Fault_Code_Description__c")
    public void setEnginefaultCodeDescription(String enginefaultCodeDescription) {
        this.enginefaultCodeDescription = enginefaultCodeDescription;
    }

    @JsonProperty("engineFaultCode")
    public String getEngineFaultCode() {
        return engineFaultCode;
    }

    @JsonProperty("Engine_Fault_Code__c")
    public void setEngineFaultCode(String engineFaultCode) {
        this.engineFaultCode = engineFaultCode;
    }

    @JsonProperty("faultCodeEngineType")
    public String getFaultCodeEngineType() {
        return faultCodeEngineType;
    }

    @JsonProperty("Fault_Code_Engine_Type__c")
    public void setFaultCodeEngineType(String faultCodeEngineType) {
        this.faultCodeEngineType = faultCodeEngineType;
    }

    @JsonProperty("symptoms")
    public String getSymptoms() {
        return symptoms;
    }

    @JsonProperty("Symptoms__c")
    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    @JsonProperty("model")
    public String getModel() {
        return model;
    }

    @JsonProperty("Model_s__c")
    public void setModel(String model) {
        this.model = model;
    }

    @JsonProperty("section")
    public String getSection() {
        return section;
    }

    @JsonProperty("Section__c")
    public void setSection(String section) {
        this.section = section;
    }

    @JsonProperty("productType")
    public String getProductType() {
        return productType;
    }

    @JsonProperty("Product_Type__c")
    public void setProductType(String productType) {
        this.productType = productType;
    }

    @JsonProperty("usefulDocuments")
    public String getUsefulDocuments() {
        return usefulDocuments;
    }

    @JsonProperty("Useful_Documents__c")
    public void setUsefulDocuments(String usefulDocuments) {
        this.usefulDocuments = usefulDocuments;
    }

    @JsonProperty("troubleshootingGuide")
    public String getTroubleshootingGuide() {
        if (troubleshootingGuide != null) {
            try {
                troubleshootingGuide = troubleshootingGuide.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
                String decodedUrl = URLDecoder.decode(troubleshootingGuide, "UTF-8");
                return decodedUrl.replace("&amp;", "&");
            } catch (Exception e) {
                LOG.error("Error decoding troubleshootingGuide text : " + troubleshootingGuide);
                return "";
            }
        }
        return troubleshootingGuide;
    }

    @JsonProperty("Troubleshooting_Guide__c")
    public void setTroubleshootingGuide(String troubleshootingGuide) {
        this.troubleshootingGuide = troubleshootingGuide;
    }

    @JsonProperty("notes")
    public String getNotes() {
        return notes;
    }

    @JsonProperty("Notes__c")
    public void setNotes(String notes) {
        this.notes = notes;
    }

    @JsonProperty("lastModifiedDate")
    public String getLastModifiedDate() {
        return lastModifiedDate;
    }

    @JsonProperty("LastModifiedDate")
    public void setLastModifiedDate(String lastModifiedDate) {
        this.lastModifiedDate = lastModifiedDate;
    }

    @JsonProperty("isVisibleInCsp")
    public boolean isVisibleInCsp() {
        return visibleInCsp;
    }

    @JsonProperty("IsVisibleInCsp")
    public void setVisibleInCsp(boolean visibleInCsp) {
        this.visibleInCsp = visibleInCsp;
    }
}
