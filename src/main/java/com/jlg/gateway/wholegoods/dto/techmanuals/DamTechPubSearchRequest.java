package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DAM assets search request for GET /api/v1/tech-manuals/updated.
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DamTechPubSearchRequest {

	private List<FacetField> facetFields = new ArrayList<>();
	private List<String> metaFieldItemGuids = new ArrayList<>();
	private int count;
	private List<SortBy> sortBy = new ArrayList<>();
	private int skip;
	private List<Integer> formatIds = new ArrayList<>();
	private boolean calculateTrueCount = true;

	@Getter
	@Setter
	@NoArgsConstructor
	@JsonInclude(JsonInclude.Include.NON_NULL)
	public static class FacetField {
		private String searchKey;
		private List<String> values;
		private String facetMode = "QueryOnly";
		private Boolean recursive;
		private String operation;
		private DateRange dateRange;
		private String missingValueHandling;

		/** Hand-written: sets only searchKey and values (facetMode keeps its default). */
		public FacetField(String searchKey, List<String> values) {
			this.searchKey = searchKey;
			this.values = values;
		}
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class DateRange {
		private String from;
		private String to;
	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SortBy {
		private String searchKey;
		private String order;
	}
}
