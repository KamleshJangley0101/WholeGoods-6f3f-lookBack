package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * One additionalMetadata entry of a DAM asset: either a single "value" or a list of "values".
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DamTechPubMetaField {

	@JsonProperty("value")
	private String value;

	@JsonProperty("values")
	private List<DamTechPubMetaOption> values;
}
