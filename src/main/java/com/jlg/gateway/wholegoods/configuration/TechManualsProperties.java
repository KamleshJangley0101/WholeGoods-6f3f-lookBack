package com.jlg.gateway.wholegoods.configuration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

/**
 * All GUIDs and filter values for GET /api/v1/tech-manuals/updated, and the settings for
 * POST /api/v1/tech-manuals/bulk-load. Bound from the "techmanuals.*" properties in application.properties.
 */
@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "techmanuals")
public class TechManualsProperties {

	private Dam dam = new Dam();
	private BulkLoad bulkLoad = new BulkLoad();
	private Search search = new Search();

	public Search getSearch() {
		return search;
	}

	public void setSearch(Search search) {
		this.search = search;
	}

	// ------------------------------------------------------------ BULK LOAD

	/** Settings for POST /api/v1/tech-manuals/bulk-load ("techmanuals.bulk-load.*"). */
	@Getter
	@Setter
	public static class BulkLoad {
		/** Machines sent to oleapis in one call. */
		private int batchSize = 100;
		/** Attempts per oleapis call before its batch goes to the failed file. */
		private int maxAttempts = 3;
		/** Wait before a retry, multiplied by the attempt number. */
		private long backoffMs = 2000;
		/** Stop calling oleapis after this many failed calls in a row. */
		private int maxConsecutiveFailedCalls = 20;
		/** Longest one oleapis call may take. */
		private long callTimeoutMs = 120000;
		/** Most machines accepted in one request. */
		private int maxMachines = 30000;
		/** Largest zip attached to one email; above this the result is split across emails. */
		private long maxAttachmentBytes = 2500000;
		/** How long a graceful shutdown waits for running jobs to email their partial results. */
		private long shutdownWaitMs = 20000;
		/**
		 * Tech manuals admins (comma-separated): receive the summary email of every job and are copied (CC) on
		 * the result emails.
		 */
		private String adminEmails = "";

		
		public void setAdminEmails(String adminEmails) {
			this.adminEmails = adminEmails != null ? adminEmails : "";
		}
	}

	// --------------------------------------------------------------- SEARCH

	/** Settings for POST /api/v1/tech-manuals/search ("techmanuals.search.*"). */
	public static class Search {
		/** Most machines accepted in one search request. */
		private int maxMachines = 100;

		public int getMaxMachines() {
			return maxMachines;
		}

		public void setMaxMachines(int maxMachines) {
			this.maxMachines = maxMachines;
		}
	}

	// ------------------------------------------------------------------ DAM

	@Getter
	@Setter
	public static class Dam {
		private int pageSize = 2000;
		private int lookbackDays = 3;
		private int maxLookbackDays = 14;
		private Retry retry = new Retry();
		private List<Integer> formatIds = new ArrayList<>();
		private Language language = new Language();
		private List<String> metaFieldItemGuids = new ArrayList<>();
		private Field field = new Field();
		private Integer originalMediaFormatId = -1;
		private Map<String, Brand> brands = new LinkedHashMap<>();
		private Audience audience = new Audience();
	}

	@Getter
	@Setter
	public static class Retry {
		private int maxAttempts = 3;
		private long backoffMs = 2000;
	}

	@Getter
	@Setter
	public static class Language {
		private String guid;
		private String value;
	}

	/** GUIDs of the additionalMetadata entries used to build the response. */
	@Getter
	@Setter
	public static class Field {
		private String manualType;
		private String publicationNumber;
		private String serialRangeStart;
		private String serialExcluded;
		private String pvc;
		private String productCode;
		private String modelNumber;
		private String marketingBrand;
		private String revision;
		private String language;
	}

	/** One DAM call per brand: channel folder plus brand-specific facets. */
	@Getter
	@Setter
	public static class Brand {
		private String channelFolder;
		/** Format: guid=value; multiple facets separated by '|'. */
		private String facets;

		/** Parses {@link #facets} into (guid, value) pairs. */
		public List<FacetValue> parseFacets() {
			List<FacetValue> result = new ArrayList<>();
			if (StringUtils.isBlank(facets)) {
				return result;
			}
			for (String facet : facets.split("\\|")) {
				String[] parts = facet.split("=", 2);
				if (parts.length == 2 && StringUtils.isNotBlank(parts[0]) && StringUtils.isNotBlank(parts[1])) {
					result.add(new FacetValue(parts[0].trim(), parts[1].trim()));
				}
			}
			return result;
		}
	}

	public record FacetValue(String guid, String value) {
	}

	@Getter
	@Setter
	public static class Audience {
		private String guid;
		private List<String> retail = new ArrayList<>();
		private List<String> traditional = new ArrayList<>();
	}
}
