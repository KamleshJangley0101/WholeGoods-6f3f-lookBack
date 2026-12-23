package com.jlg.gateway.wholegoods.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;

import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.GeneralException;
import com.jlg.gateway.wholegoods.exception.ServiceException;

public abstract class MapicsClient<I, O> implements InitializingBean{
	private static Logger LOG = LoggerFactory.getLogger(MapicsClient.class);
	protected static final Logger LogAnalytics = LoggerFactory.getLogger("analytics");

	public static final     String      NO_RESULT   = "Procedure did not return any results";
	public static final     String      MULT_RESULT = "Procedure returned multiple result sets";
	public static final     String      BAD_RESULT  = "Procedure returned unrecognized result";
	public static final     String      BAD_REQUEST  = "Invalid request parameters";
	public static final     String      SERVICE_EXCEPTION  = "Service failed to process the request";

	public O executeSP(SimpleJdbcCall storedProc, Map<String, Object> inputs, I request){
		LOG.info("Calling Mapics SP");

		try {
			LOG.info("Execute {} : Request({})}", getServiceName(), inputs);
			storedProc.withoutProcedureColumnMetaDataAccess();
			Map<String,Object>  output= storedProc.execute(inputs);
			LOG.info("Response -> {}", output);
			List<Map<String,Object>> spResponse = processProcResult(request, output);
			return mapResponse(spResponse);
		}
		catch (org.springframework.dao.NonTransientDataAccessException e) {
			logFailure(request);
			String  mesg    = e.getMessage();
			LOG.error("Mapics Error : {}", mesg);
			throw new BadRequestException(new ErrorMessage(400, "MAPICS", getServiceName(), mesg, BAD_REQUEST, null));
		}
		catch (org.springframework.dao.DataAccessException e) {
			logFailure(request);
			String  mesg    = e.getMessage();
			LOG.error("Mapics Error : {}", mesg);
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), mesg, SERVICE_EXCEPTION, null));
		}
	}
	
	public List<Map<String,Object>> processProcResult(I request, Map<String,Object> result)
		throws GeneralException
	{ 
		if(result.size() == 0){
			logFailure(request);
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), NO_RESULT, NO_RESULT, null));
		}else if(result.size() > 1){
			logFailure(request);
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), MULT_RESULT, MULT_RESULT, null));
		}

		Object  value   = result.values().toArray()[0];
		if ( !(value instanceof List) ) {
			String  message = BAD_RESULT + ": expected List, got " + value.getClass().getName();
			LOG.error("{} {}", message, value);
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), message, message, null));
		}

		@SuppressWarnings("unchecked")
		List<Map<String,Object>>    list        = (List<Map<String,Object>>) value;

		for (Object obj : list) {
			if ( !(obj instanceof Map) ) {
				logFailure(request);
				String  message = BAD_RESULT + ": expected Map, got " + obj.getClass().getName();
				LOG.error("{} {}", message, obj);
				throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), message, message, null));
			}
		}

		return list;
	}
	
	protected BigDecimal getBigDecimalValue(Map<String, Object> spOutput, String key){
		Object value = spOutput.get(key);
		if(value == null){
			return BigDecimal.ZERO;
		}
		return (BigDecimal)value;
	}
	
	protected String getStringValue(Map<String, Object> spOutput, String key){
		Object value = spOutput.get(key);
		if(value == null){
			return "";
		}
		return ((String)value).trim();
	}
	
	protected abstract String getRequestLogParams(I request);
	
	protected abstract O mapResponse(List<Map<String,Object>> reponse);
	
	protected abstract String getServiceName();
	
	protected String getFormattedServiceName(){
		return StringUtils.rightPad(getServiceName(), 30);
	}
	
	private void logFailure(I request) {
		LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
	}
	
}
