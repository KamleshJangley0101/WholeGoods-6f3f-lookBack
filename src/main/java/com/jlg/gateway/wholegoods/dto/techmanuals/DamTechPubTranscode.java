package com.jlg.gateway.wholegoods.dto.techmanuals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * One entry of a DAM asset's "transcodes" list.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DamTechPubTranscode {

	@JsonProperty("mediaFormatId")
	private Integer mediaFormatId;

	@JsonProperty("url")
	private String url;
}
