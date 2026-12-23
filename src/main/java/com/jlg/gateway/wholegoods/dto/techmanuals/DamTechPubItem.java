package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Getter;
import lombok.Setter;

/**
 * One asset in the DAM search response.
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class DamTechPubItem {

	@JsonProperty("assetId")
	private Long assetId;

	@JsonProperty("itemId")
	private Long itemId;

	@JsonProperty("title")
	private String title;

	@JsonProperty("uploadDate")
	private String uploadDate;

	@JsonProperty("lastModified")
	private String lastModified;

	@JsonProperty("pdfUrl")
	private String pdfUrl;

	@JsonProperty("transcodes")
	private List<DamTechPubTranscode> transcodes = new ArrayList<>();

	@JsonProperty("additionalMetadata")
	private Map<String, DamTechPubMetaField> additionalMetadata;
}
