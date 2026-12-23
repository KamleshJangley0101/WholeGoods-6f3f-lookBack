package com.jlg.gateway.wholegoods.configuration;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

import com.zaxxer.hikari.HikariDataSource;

@Configuration
public class MapicsPersistenceConfig {

	private static Logger LOG = LoggerFactory.getLogger(MapicsPersistenceConfig.class);

	@Autowired
	Environment env;
	
	@Value("${mapics.datasource.username}")
	private String userName;
	@Value("${mapics.datasource.password}")
	private String password;
	@Value("${mapics.datasource.jdbcUrl}")
	private String jdbcUrl;
	@Value("${mapics.datasource.driverClassName}")
	private String driverClassName;
	

	@Bean(name = "jdbcTemplateWholeGoodsMapics")
	@Primary
	public JdbcTemplate jdbcTemplate(@Qualifier("mapicsWholeGoodsDS") DataSource dataSource) {
		LOG.debug("MAPICS DB : {}", dataSource);
		return new JdbcTemplate(dataSource);
	}

	/*@Bean(name = "mapicsWholeGoodsDS")
	@ConfigurationProperties(prefix = "mapics.datasource")
	public DataSource as400DataSource() {
		HikariDataSource dataSource = (HikariDataSource) DataSourceBuilder.create().build();
		dataSource.setConnectionTimeout(20000);
		return dataSource;
	}*/
	
	@Bean(name = "mapicsWholeGoodsDS")
	@Primary
	public DataSource as400DataSource() {
		LOG.info("User >: " + userName);
		LOG.info("jdbcUrl : " + jdbcUrl);
		LOG.info("driverClassName : " + driverClassName);
		
		HikariDataSource ds = (HikariDataSource)DataSourceBuilder
	        .create()
	        .username(userName)
	        .password(password)
	        .url(jdbcUrl)
	        .driverClassName(driverClassName)
	        .build();
		ds.setConnectionTestQuery("SELECT 1 FROM SYSIBM.SYSDUMMY1");
		ds.setConnectionTimeout(20000);
	    
	    return ds;
	}
	
		//	mapics.datasource.connectionPool.initialSize: 5
		//	mapics.datasource.connectionPool.maxActive: 20
		//	mapics.datasource.testOnBorrow: true
}
