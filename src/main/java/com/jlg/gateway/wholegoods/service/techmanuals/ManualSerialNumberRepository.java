package com.jlg.gateway.wholegoods.service.techmanuals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ManualSerialNumberRepository {

	private static final Logger LOG = LoggerFactory.getLogger(ManualSerialNumberRepository.class);
	private static final String RESULT_SET = "rs_serialNumberByManual";
	private static final String SP_SCHEMA = "manuals";
	private static final String SP_NAME = "sp_GetSerialNumberByManual";
	private static final String SP_PARAM = "p_manuals_json";

	
	@Qualifier("azureSqlJdbcTemplate")
	private final JdbcTemplate azureSqlJdbcTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	/**
	 * Returns publicationNumber -> serialNumber. When a publicationNumber is returned more than once,
	 * the first row wins. On any failure the error is logged and an empty map is returned, so the
	 * endpoint still succeeds with specialSerialNumber left blank.
	 */
	public Map<String, String> getSerialNumbersByManual(List<ManualBrandRef> refs) {
		List<ManualBrandRef> validRefs = new ArrayList<>();
		if (refs != null) {
			for (ManualBrandRef ref : refs) {
				if (ref != null && StringUtils.isNotBlank(ref.publicationNumber())) {
					validRefs.add(ref);
				}
			}
		}
		if (validRefs.isEmpty()) {
			return Collections.emptyMap();
		}

		try {
			String json = objectMapper.writeValueAsString(validRefs);
			LOG.info("[TechManuals] Calling {}.{} for {} publication number(s)", SP_SCHEMA, SP_NAME, validRefs.size());
			LOG.debug("[TechManuals] {} input: {}", SP_NAME, json);

			SimpleJdbcCall jdbcCall = new SimpleJdbcCall(azureSqlJdbcTemplate)
					.withSchemaName(SP_SCHEMA)
					.withProcedureName(SP_NAME)
					.returningResultSet(RESULT_SET, (rs, rowNum) -> new SerialNumberRow(
							rs.getString("publicationNumber"), rs.getString("serialNumber")));

			SqlParameterSource in = new MapSqlParameterSource().addValue(SP_PARAM, json);
			Map<String, Object> out = jdbcCall.execute(in);

			@SuppressWarnings("unchecked")
			List<SerialNumberRow> rows = (List<SerialNumberRow>) out.get(RESULT_SET);

			Map<String, String> result = new LinkedHashMap<>();
			if (rows != null) {
				for (SerialNumberRow row : rows) {
					if (StringUtils.isNotBlank(row.publicationNumber())) {
						// first row wins
						result.putIfAbsent(row.publicationNumber().trim(), StringUtils.defaultString(row.serialNumber()));
					}
				}
			}
			LOG.info("[TechManuals] {} returned {} row(s), {} distinct publication number(s)", SP_NAME,
					rows != null ? rows.size() : 0, result.size());
			return result;
		} catch (Exception ex) {
			LOG.error("[TechManuals] {}.{} failed for {} publication number(s). specialSerialNumber will be left blank.",
					SP_SCHEMA, SP_NAME, validRefs.size(), ex);
			return Collections.emptyMap();
		}
	}
	
	public record ManualBrandRef(@JsonProperty("publicationNumber") String publicationNumber,
			@JsonProperty("Brand") String brand) {
	}

	private record SerialNumberRow(String publicationNumber, String serialNumber) {
	}
}
