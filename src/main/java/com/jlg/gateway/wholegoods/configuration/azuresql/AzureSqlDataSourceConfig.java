package com.jlg.gateway.wholegoods.configuration.azuresql;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import com.zaxxer.hikari.HikariDataSource;

/**
 * Azure SQL connection
 */
@Configuration
public class AzureSqlDataSourceConfig {

	@Bean("azureSqlDataSourceProperties")
	@ConfigurationProperties("azuresql.datasource")
	public DataSourceProperties azureSqlDataSourceProperties() {
		return new DataSourceProperties();
	}

	@Bean("azureSqlDataSource")
	@ConfigurationProperties("azuresql.datasource.hikari")
	public HikariDataSource azureSqlDataSource(
			@Qualifier("azureSqlDataSourceProperties") DataSourceProperties properties) {
		// driver resolved from the jdbc:sqlserver: URL; no driver-class-name needed
		return properties.initializeDataSourceBuilder().type(HikariDataSource.class).build();
	}

	@Bean("azureSqlJdbcTemplate")
	public JdbcTemplate azureSqlJdbcTemplate(@Qualifier("azureSqlDataSource") DataSource dataSource) {
		return new JdbcTemplate(dataSource);
	}
}
