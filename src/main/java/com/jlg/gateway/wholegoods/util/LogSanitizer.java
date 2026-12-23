package com.jlg.gateway.wholegoods.util;

import java.util.Collection;

/**
 * Makes user-provided values safe to write to the logs.
 */
public final class LogSanitizer {

	private LogSanitizer() {
	}

	/** The value with every CR and LF replaced by a space; null stays null. */
	public static String sanitize(String value) {
		if (value == null) {
			return null;
		}
		return value.replace('\r', ' ').replace('\n', ' ');
	}

	/** The values as one log-safe string, in the usual list form ("[a, b]"); null stays null. */
	public static String sanitize(Collection<?> values) {
		if (values == null) {
			return null;
		}
		return sanitize(values.toString());
	}
}
