package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The details of one bulk-load job, used in its log lines and emails.
 * <p>
 */
@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonPropertyOrder({ "traceId", "startedAt", "customerNumber", "customerType", "emailAddress" })
public class BulkLoadJobInfo {

	private String traceId;
	/** ISO-8601 instant (UTC). */
	private String startedAt;
	private String customerNumber;
	private String customerType;
	private List<String> emailAddress = new ArrayList<>();

	public BulkLoadJobInfo(String traceId, String startedAt, String customerNumber, String customerType,
			List<String> emailAddress) {
		this.traceId = traceId;
		this.startedAt = startedAt;
		this.customerNumber = customerNumber;
		this.customerType = customerType;
		setEmailAddress(emailAddress);
	}

	public void setEmailAddress(List<String> emailAddress) {
		this.emailAddress = emailAddress != null ? new ArrayList<>(emailAddress) : new ArrayList<>();
	}
}
