package com.jlg.gateway.wholegoods.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class DamSearchManualMetadataFacetField {

    private String searchKey;
    private String[] values;
    private String facetMode = "QueryOnly";
    private Boolean recursive;
    private String operation;
    private String missingValueHandling;
    private DateRange dateRange;

    public DamSearchManualMetadataFacetField() {}

    public DamSearchManualMetadataFacetField(String searchKey, String[] values) {
        this.searchKey = searchKey;
        this.values = values;
    }

    // Getters and Setters
    public String getSearchKey() {
        return searchKey;
    }

    public void setSearchKey(String searchKey) {
        this.searchKey = searchKey;
    }

    public String[] getValues() {
        return values;
    }

    public void setValues(String[] values) {
        this.values = values;
    }

    public String getFacetMode() {
        return facetMode;
    }

    public void setFacetMode(String facetMode) {
        this.facetMode = facetMode;
    }

    public Boolean getRecursive() {
        return recursive;
    }

    public void setRecursive(Boolean recursive) {
        this.recursive = recursive;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getMissingValueHandling() {
        return missingValueHandling;
    }

    public void setMissingValueHandling(String missingValueHandling) {
        this.missingValueHandling = missingValueHandling;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public void setDateRange(DateRange dateRange) {
        this.dateRange = dateRange;
    }

    public static class DateRange {
        private String from;
        private String to;

        public DateRange() {}

        public DateRange(String from, String to) {
            this.from = from;
            this.to = to;
        }

        public String getFrom() {
            return from;
        }

        public void setFrom(String from) {
            this.from = from;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }
    }
}