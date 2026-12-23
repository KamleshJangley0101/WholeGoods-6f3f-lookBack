package com.jlg.gateway.wholegoods.service;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.NoDataFoundException;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.vo.PvcLookupRequestVO;
import com.jlg.gateway.wholegoods.vo.PvcLookupResponseV2VO;

@Service
public class PvcLookupServiceV2 extends MapicsClient<PvcLookupRequestVO, PvcLookupResponseV2VO>{

	private static Logger LOG = LoggerFactory.getLogger(PvcLookupServiceV2.class);
	
	protected static final String SP_PVCLOOKUP   = "SPOLEPVC";
	protected SimpleJdbcCall pvcLookupSP;
	protected String requestLogParams;

	@Qualifier("jdbcTemplateWholeGoodsMapics")
	@Autowired JdbcTemplate jdbcTemplateMapics;

	@Autowired
	public void initialize(JdbcTemplate jdbcTemplate) {
		pvcLookupSP  = new SimpleJdbcCall(jdbcTemplateMapics);
		pvcLookupSP.withProcedureName(SP_PVCLOOKUP).withoutProcedureColumnMetaDataAccess();

		pvcLookupSP.addDeclaredParameter(new SqlParameter("ENV",    Types.VARCHAR));
		pvcLookupSP.addDeclaredParameter(new SqlParameter("SERIAL", Types.VARCHAR));

	}
	
	public PvcLookupResponseV2VO lookup(PvcLookupRequestVO request){
		PvcLookupResponseV2VO response = null;
		try{
			response = new PvcLookupResponseV2VO();
			Map<String, Object> spRequest = mapRequest(request);
			response = executeSP(pvcLookupSP, spRequest, request);
		}catch(Exception exception){
			LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
			LOG.error("Mapics PVC lookup  service Exception -> {}", exception);
			String errorMessage = String.format("%s failed to process. \n Reason: %s . \n Request: %s", getServiceName(), exception, getRequestLogParams(request));
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), errorMessage, exception.getMessage(), null));
		}
		if("9999".equals(response.getPvcNumber()) && StringUtils.isBlank(response.getaItemNumber())) {
			LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
			LOG.error("Mapics PVC lookup  did not find data for serial number -> {}", request.getSerialNumber());
			String errorMessage = String.format("No data found for given serial number : {}", request.getSerialNumber());
			throw new NoDataFoundException(new ErrorMessage(404, "MAPICS", getServiceName(), errorMessage, "No data found for given serialNumber", null));
		}
		LOG.info("Mapics PVC lookup service completed execution");
		LogAnalytics.info("{} : Success. Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
		return response;
	}

	public Map<String, Object> mapRequest(PvcLookupRequestVO request) {
		Map<String,Object>  inputs  = new HashMap<String,Object>(10);
		inputs.put("ENV",  request.getEnvironment());
		inputs.put("SERIAL",  request.getSerialNumber());
		return inputs;
	}
	
	@Override
	public PvcLookupResponseV2VO mapResponse(List<Map<String,Object>> spOutputList){
		LOG.info("Mapping PVC lookup Response from SP");
		PvcLookupResponseV2VO response = new PvcLookupResponseV2VO();
		Map<String, Object> spOutput = spOutputList.get(0);
		response.setPvcNumber(getBigDecimalValue(spOutput,"Retpvc").toString());
		response.setProductCode(getStringValue(spOutput,"Retmopdcd").toString());
		response.setProductDescription(getStringValue(spOutput,"Retprdesc").toString());
		response.setModelNumber(getStringValue(spOutput,"Retmomodel").toString());
		response.setaItemNumber(getStringValue(spOutput,"Retmoanbr").toString());
		response.setActualShipmentDate(getBigDecimalValue(spOutput,"Retmosdte").toString());
		response.setEquipmentType(getStringValue(spOutput,"retpfdesc").toString());
		response.setEquipmentTypeDescription(getStringValue(spOutput,"retdeckdesc").toString());
		return response;
	}
	
	
	@Override
	public void afterPropertiesSet() throws Exception {
		
	}

	@Override
	protected String getServiceName() {
		return WholeGoodsConstants.PVC_LOOKUP_SERVICE;
	}

	@Override
	protected String getRequestLogParams(PvcLookupRequestVO request) {
		return String.format("Erp: %s, SerialNumber: %s", request.getEnvironment(), request.getSerialNumber());
	}

}
