package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response of GET /api/v1/tech-manuals/updated: { "data": [ ... ] }
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdatedTechManualsResponseDTO {

	private List<UpdatedTechManualDTO> data = new ArrayList<>();

	/** Hand-written on purpose: a null list becomes an empty one. */
	public UpdatedTechManualsResponseDTO(List<UpdatedTechManualDTO> data) {
		this.data = data != null ? data : new ArrayList<>();
	}
}
