package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * DAM assets search response for GET /api/v1/tech-manuals/updated.
 * Separate from the /manuals/metadata response DTOs.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DamTechPubSearchResponse {

	@JsonProperty("items")
	private List<DamTechPubItem> items = new ArrayList<>();

	@JsonProperty("total")
	private Integer total;

	@JsonProperty("trueTotal")
	private Integer trueTotal;

	@JsonProperty("hasError")
	private Boolean hasError;

	@JsonProperty("errorMessage")
	private String errorMessage;
}
