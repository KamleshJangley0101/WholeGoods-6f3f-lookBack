package com.jlg.gateway.wholegoods.vo;

import java.util.List;

public class DamSearchManualMetadataRequest {

    private List<DamSearchManualMetadataFacetField> facetFields;
    private List<String> metaFieldItemGuids;
    private int count = 2000;
    private List<SortBy> sortBy;
    private int skip = 0;
    private List<Integer> formatIds;
    private boolean calculateTrueCount = true;

    public DamSearchManualMetadataRequest() {
        super();
    }

    public DamSearchManualMetadataRequest(List<DamSearchManualMetadataFacetField> facetFields,
                                          List<String> metaFieldItemGuids,
                                          List<SortBy> sortBy,
                                          List<Integer> formatIds) {
        super();
        this.facetFields = facetFields;
        this.metaFieldItemGuids = metaFieldItemGuids;
        this.sortBy = sortBy;
        this.formatIds = formatIds;
    }

    // Getters and Setters
    public List<DamSearchManualMetadataFacetField> getFacetFields() {
        return facetFields;
    }

    public void setFacetFields(List<DamSearchManualMetadataFacetField> facetFields) {
        this.facetFields = facetFields;
    }

    public List<String> getMetaFieldItemGuids() {
        return metaFieldItemGuids;
    }

    public void setMetaFieldItemGuids(List<String> metaFieldItemGuids) {
        this.metaFieldItemGuids = metaFieldItemGuids;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<SortBy> getSortBy() {
        return sortBy;
    }

    public void setSortBy(List<SortBy> sortBy) {
        this.sortBy = sortBy;
    }

    public int getSkip() {
        return skip;
    }

    public void setSkip(int skip) {
        this.skip = skip;
    }

    public List<Integer> getFormatIds() {
        return formatIds;
    }

    public void setFormatIds(List<Integer> formatIds) {
        this.formatIds = formatIds;
    }

    public boolean isCalculateTrueCount() {
        return calculateTrueCount;
    }

    public void setCalculateTrueCount(boolean calculateTrueCount) {
        this.calculateTrueCount = calculateTrueCount;
    }

    public static class SortBy {
        private String searchKey;
        private String order;

        public SortBy() {}

        public SortBy(String searchKey, String order) {
            this.searchKey = searchKey;
            this.order = order;
        }

        public String getSearchKey() {
            return searchKey;
        }

        public void setSearchKey(String searchKey) {
            this.searchKey = searchKey;
        }

        public String getOrder() {
            return order;
        }

        public void setOrder(String order) {
            this.order = order;
        }
    }
}