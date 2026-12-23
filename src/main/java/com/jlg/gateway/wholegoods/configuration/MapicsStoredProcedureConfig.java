package com.jlg.gateway.wholegoods.configuration;


import java.util.HashMap;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.annotation.Configuration;

//@Configuration
public class MapicsStoredProcedureConfig implements InitializingBean {
    private static Logger LOG = LoggerFactory.getLogger(MapicsStoredProcedureConfig.class);

	protected Map<String,String> schemaMap;
	
	@Value("${mapics.storedprocedure.schema.default}")
	private String defaultSchema;
	
	@Value("${mapics.storedprocedure.schema.override}")
	private String[] procedures;
	
	public String getSchema(String procedure)
	{
		String schema = schemaMap.get(procedure);
		return (schema == null) ? defaultSchema : schema;
	}

	public void afterPropertiesSet()
	{
		schemaMap = new HashMap<String,String>();
		if (StringUtils.isBlank(defaultSchema)) {
			LOG.info("Mapics Stored Procedures do not have a default schema");
		}
		else {
			LOG.info("Mapics Stored Procedures default to schema {}", defaultSchema);
		}
		LOG.debug("Stored procedure override {}", (Object) procedures);
		if (procedures != null) {
			for (String procedure : procedures) {
				String[] tokens = procedure.split("/");
				if (tokens.length == 2) {
					LOG.info("Stored procedure {} override to {}", tokens[1],
					         (StringUtils.isBlank(tokens[0]) ? "\"\"" : tokens[0]));
					schemaMap.put(tokens[1],tokens[0]);
				}
			}
		}
	}
}
