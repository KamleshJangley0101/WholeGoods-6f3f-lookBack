package com.jlg.gateway.wholegoods.dto.techmanuals;

import java.util.Optional;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum CustomerType {
	RETAIL("retail"),
	TRADITIONAL("traditional");

	private final String headerValue;

	public static Optional<CustomerType> fromHeader(String value) {
		if (value == null) {
			return Optional.empty();
		}
		String trimmed = value.trim();
		for (CustomerType type : values()) {
			if (type.headerValue.equalsIgnoreCase(trimmed)) {
				return Optional.of(type);
			}
		}
		return Optional.empty();
	}
}
