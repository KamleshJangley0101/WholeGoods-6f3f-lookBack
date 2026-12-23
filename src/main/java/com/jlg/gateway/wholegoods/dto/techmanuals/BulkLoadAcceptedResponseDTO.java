package com.jlg.gateway.wholegoods.dto.techmanuals;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 200 response of POST /api/v1/tech-manuals/bulk-load: the load has started in the background.
 * traceId is the request's jlg-trace-id; every log line of the job carries it.
 * validMachines have all four fields and are sent to oleapis (in totalCalls calls); invalidMachines miss at
 * least one field and go straight to the failed file.
 * <p>

 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({ "message", "traceId", "totalMachines", "validMachines", "invalidMachines", "totalCalls" })
public class BulkLoadAcceptedResponseDTO {

	private String message;
	private String traceId;
	private int totalMachines;
	private int validMachines;
	private int invalidMachines;
	private int totalCalls;
}
