package com.jlg.gateway.wholegoods.dto.techmanuals;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DamTechPubMetaOption {

	@JsonProperty("label")
	private String label;

	@JsonProperty("comboId")
	private Long comboId;
}
