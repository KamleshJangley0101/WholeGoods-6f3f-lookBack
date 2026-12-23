package com.jlg.gateway.wholegoods.mapper.techmanuals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import com.jlg.gateway.wholegoods.configuration.TechManualsProperties;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubItem;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubMetaField;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubMetaOption;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubTranscode;
import com.jlg.gateway.wholegoods.dto.techmanuals.UpdatedTechManualDTO;

import lombok.RequiredArgsConstructor;

/**
 * Maps a DAM asset to an {@link UpdatedTechManualDTO}.
 * isNew / isUpdated / isMetaUpdated and specialSerialNumber are set later by TechManualsService.
 */
@Component
@RequiredArgsConstructor
public class DamTechPubMapper {

	private static final String PVC_DELIMITER = ";";

	private final TechManualsProperties properties;

	public UpdatedTechManualDTO toDto(DamTechPubItem item) {
		return toDto(item, false);
	}

	public UpdatedTechManualDTO toDto(DamTechPubItem item, boolean confirmedHinowa) {
		TechManualsProperties.Dam dam = properties.getDam();
		TechManualsProperties.Field field = dam.getField();
		Map<String, DamTechPubMetaField> meta = item.getAdditionalMetadata();

		UpdatedTechManualDTO dto = new UpdatedTechManualDTO();
		dto.setDocumentName(StringUtils.defaultString(item.getTitle()));
		dto.setDocumentType(labels(meta, field.getManualType()));
		dto.setPublicationNumber(value(meta, field.getPublicationNumber()));
		dto.setReleaseDate(StringUtils.defaultString(item.getUploadDate()));
		dto.setModifiedDate(StringUtils.defaultString(item.getLastModified()));
		dto.setSerialNumberRange(value(meta, field.getSerialRangeStart()));
		dto.setSerialNumberExcluded(value(meta, field.getSerialExcluded()));
		dto.setPvcCode(splitPvc(value(meta, field.getPvc())));
		dto.setProductCode(labels(meta, field.getProductCode()));
		dto.setModelNumber(labels(meta, field.getModelNumber()));
		dto.setManualCode(labels(meta, field.getMarketingBrand()));
		if (confirmedHinowa && isBlankMarketingBrand(meta, field.getMarketingBrand())
				&& dto.getManualCode().isEmpty()) {
			dto.getManualCode().add("HINOWA");
		}
		dto.setRevision(value(meta, field.getRevision()));
		dto.setLanguage(labelForComboId(meta, field.getLanguage(), dam.getLanguage().getValue()));
		dto.setUrl(resolveUrl(item));
		return dto;
	}

	/** Single "value" of a metadata entry, or "" when missing. */
	private String value(Map<String, DamTechPubMetaField> meta, String guid) {
		DamTechPubMetaField metaField = get(meta, guid);
		if (metaField == null || metaField.getValue() == null) {
			return "";
		}
		return metaField.getValue();
	}

	/** All values[].label of a metadata entry, or [] when missing. */
	private List<String> labels(Map<String, DamTechPubMetaField> meta, String guid) {
		List<String> labels = new ArrayList<>();
		DamTechPubMetaField metaField = get(meta, guid);
		if (metaField == null || metaField.getValues() == null) {
			return labels;
		}
		for (DamTechPubMetaOption option : metaField.getValues()) {
			if (option != null && StringUtils.isNotBlank(option.getLabel())) {
				labels.add(option.getLabel());
			}
		}
		return labels;
	}

	/** Label of the values[] entry whose comboId matches, or "" when not found. */
	private String labelForComboId(Map<String, DamTechPubMetaField> meta, String guid, String comboId) {
		DamTechPubMetaField metaField = get(meta, guid);
		if (metaField == null || metaField.getValues() == null || StringUtils.isBlank(comboId)) {
			return "";
		}
		for (DamTechPubMetaOption option : metaField.getValues()) {
			if (option != null && option.getComboId() != null
					&& comboId.trim().equals(String.valueOf(option.getComboId()))) {
				return StringUtils.defaultString(option.getLabel());
			}
		}
		return "";
	}

	/** Splits the semicolon-delimited PVC string, trimming and dropping blanks. */
	private List<String> splitPvc(String pvc) {
		List<String> result = new ArrayList<>();
		if (StringUtils.isBlank(pvc)) {
			return result;
		}
		for (String part : StringUtils.splitByWholeSeparator(pvc, PVC_DELIMITER)) {
			if (StringUtils.isNotBlank(part)) {
				result.add(part.trim());
			}
		}
		return result;
	}

	/** pdfUrl, falling back to the url of the original transcode (mediaFormatId -1). */
	private String resolveUrl(DamTechPubItem item) {
		if (StringUtils.isNotBlank(item.getPdfUrl())) {
			return item.getPdfUrl();
		}
		if (item.getTranscodes() == null) {
			return "";
		}
		Integer originalFormatId = properties.getDam().getOriginalMediaFormatId();
		for (DamTechPubTranscode transcode : item.getTranscodes()) {
			if (transcode != null && Objects.equals(originalFormatId, transcode.getMediaFormatId())
					&& StringUtils.isNotBlank(transcode.getUrl())) {
				return transcode.getUrl();
			}
		}
		return "";
	}

	private boolean isBlankMarketingBrand(Map<String, DamTechPubMetaField> meta, String guid) {
		DamTechPubMetaField metaField = get(meta, guid);
		if (metaField == null) {
			return true;
		}
		if (StringUtils.isNotBlank(metaField.getValue())) {
			return false;
		}
		if (metaField.getValues() == null || metaField.getValues().isEmpty()) {
			return true;
		}
		for (DamTechPubMetaOption option : metaField.getValues()) {
			if (option != null && StringUtils.isNotBlank(option.getLabel())) {
				return false;
			}
		}
		return true;
	}

	private DamTechPubMetaField get(Map<String, DamTechPubMetaField> meta, String guid) {
		if (meta == null || StringUtils.isBlank(guid)) {
			return null;
		}
		return meta.get(guid);
	}
}
