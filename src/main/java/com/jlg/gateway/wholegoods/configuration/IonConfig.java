package com.jlg.gateway.wholegoods.configuration;

import java.util.HashMap;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IonConfig {

	@Bean
	public Map<String, String> metaData(){
		Map<String, String> metaData = new HashMap<>();
		metaData.put("l8srln", "serialNumber");
		metaData.put("l8sitm", "parentDrawingNumber");
		metaData.put("l8citm", "componentItemNumber");
		metaData.put("l8desc", "partDescription");
		metaData.put("l8csrl", "componentSerialNumber");
		metaData.put("l8iqty", "quantity");
		metaData.put("l8uoms", "uom");
		metaData.put("l8drev", "dwgRev");
		metaData.put("l8cmty", "commodityCode");
		metaData.put("l8uflg", "flag");
		metaData.put("l8updt", "date");
		metaData.put("l8ornm", "machineTrackingNumber");
		metaData.put("l8opcl", "optionalClass");
		metaData.put("l8opcd", "optionCode");
		metaData.put("l8sqll", "levelToken");
		metaData.put("l8site", "siteID");
		metaData.put("l8ityp", "itemType");
		metaData.put("l8cin1", "componentPart1Number");
		metaData.put("l8itd1", "componentPart1Description");
		metaData.put("l8qty1", "componentPart1Quantity");
		metaData.put("l8cin3", "componentPart3Number");
		metaData.put("l8itd3", "componentPart3Description");
		metaData.put("l8qty3", "componentPart3Quantity");
		metaData.put("l8cin4", "componentPart4Number");
		metaData.put("l8itd4", "componentPart4Description");
		metaData.put("l8qty4", "componentPart4Quantity");
		metaData.put("l8cin8", "componentPart8Number");
		metaData.put("l8itd8", "componentPart8Description");
		metaData.put("l8qty8", "componentPart8Quantity");



		return metaData;
	}
}
