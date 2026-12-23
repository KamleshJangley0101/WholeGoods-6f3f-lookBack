package com.jlg.gateway.wholegoods.service;

import java.sql.Types;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.vo.ANumberLookupRequestVO;
import com.jlg.gateway.wholegoods.vo.ANumberLookupResponseVO;

@Service
public class AnumberLookupService extends MapicsClient<ANumberLookupRequestVO, ANumberLookupResponseVO>{

	private static Logger LOG = LoggerFactory.getLogger(CostService.class);
	
	protected static final String SP_ANUMBER   = "sppro001";
	protected SimpleJdbcCall aNumberLookupSP;
	protected String requestLogParams;

	@Qualifier("jdbcTemplateWholeGoodsMapics")
	@Autowired JdbcTemplate jdbcTemplateMapics;

	@Autowired
	public void initialize(JdbcTemplate jdbcTemplate) {
		aNumberLookupSP  = new SimpleJdbcCall(jdbcTemplateMapics);
		aNumberLookupSP.withProcedureName(SP_ANUMBER).withoutProcedureColumnMetaDataAccess();

		aNumberLookupSP.addDeclaredParameter(new SqlParameter("ERPENV",    Types.VARCHAR));
		aNumberLookupSP.addDeclaredParameter(new SqlParameter("productCode", Types.VARCHAR));
		aNumberLookupSP.addDeclaredParameter(new SqlParameter("configCode", Types.VARCHAR));
		aNumberLookupSP.addDeclaredParameter(new SqlParameter("paintGroupCode", Types.VARCHAR));

	}
	
	public ANumberLookupResponseVO getCost(ANumberLookupRequestVO request){
		ANumberLookupResponseVO response = null;
		try{
			response = new ANumberLookupResponseVO();
			Map<String, Object> spRequest = mapRequest(request);
			response = executeSP(aNumberLookupSP, spRequest, request);
			
			LOG.info("Mapics ANumberLookup service completed execution");
			LogAnalytics.info("{} : Success. Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
		}catch(Exception exception){
			LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
			LOG.error("Mapics ANumberLookup service Exception -> {}", exception);
			String errorMessage = String.format("%s failed to process. \n Reason: %s . \n Request: %s", getServiceName(), exception, getRequestLogParams(request));
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), errorMessage, exception.getMessage(), null));
		}
		return response;
	}

	public Map<String, Object> mapRequest(ANumberLookupRequestVO request) {
		Map<String,Object>  inputs  = new HashMap<String,Object>(10);
		inputs.put("ERPENV",  request.getEnvironment());
		inputs.put("productCode",  request.getProductCode());
		inputs.put("configCode",  request.getConfigCode());
		inputs.put("paintGroupCode",  request.getPaintGroupCode());
		return inputs;
	}
	
	@Override
	public ANumberLookupResponseVO mapResponse(List<Map<String,Object>> spOutputList){
		LOG.info("Mapping ANumberLookup Response from SP");
		ANumberLookupResponseVO response = new ANumberLookupResponseVO();
		Map<String, Object> spOutput = spOutputList.get(0);
		response.setaNumber(getStringValue(spOutput,"R#ANUMBER").toString());
		response.setStandardCost(getBigDecimalValue(spOutput,"R#STDCOST").toString());
		response.setPackageName(getStringValue(spOutput,"R#PACKAGE").toString());
		response.setPackageStandardArray(getStringValue(spOutput,"R#PKGCLSCD").toString());
		return response;
	}
	
	
	@Override
	public void afterPropertiesSet() throws Exception {
		
	}

	@Override
	protected String getServiceName() {
		return WholeGoodsConstants.ANUMBER_LOOKUP_SERVICE;
	}

	@Override
	protected String getRequestLogParams(ANumberLookupRequestVO request) {
		return String.format("Erp: %s, productCode: %s, configCode: %s, paintGroupCode: %s", request.getEnvironment(), request.getProductCode(), request.getConfigCode(), request.getPaintGroupCode());
	}

}
