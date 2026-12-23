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
import com.jlg.gateway.wholegoods.vo.CostRequestVO;
import com.jlg.gateway.wholegoods.vo.CostResponseVO;

@Service
public class CostService extends MapicsClient<CostRequestVO, CostResponseVO>{

	private static Logger LOG = LoggerFactory.getLogger(CostService.class);
	
	protected static final String SP_COST   = "sppro002";
	protected SimpleJdbcCall costSP;
	protected String requestLogParams;

	@Qualifier("jdbcTemplateWholeGoodsMapics")
	@Autowired JdbcTemplate jdbcTemplateMapics;

	@Autowired
	public void initialize(JdbcTemplate jdbcTemplate) {
		costSP  = new SimpleJdbcCall(jdbcTemplateMapics);
		costSP.withProcedureName(SP_COST).withoutProcedureColumnMetaDataAccess();

		costSP.addDeclaredParameter(new SqlParameter("ERPENV",    Types.VARCHAR));
		costSP.addDeclaredParameter(new SqlParameter("opportunityProductId", Types.VARCHAR));
		costSP.addDeclaredParameter(new SqlParameter("aNumber", Types.VARCHAR));
	}
	
	public CostResponseVO getCost(CostRequestVO request){
		CostResponseVO response = null;
		try{
			response = new CostResponseVO();
			Map<String, Object> spRequest = mapRequest(request);
			response = executeSP(costSP, spRequest, request);
			response.setaNumber(request.getaNumber());
			response.setOpportunityProductId(request.getOpportunityProductId());
			
			LOG.info("Mapics Cost service completed execution");
			LogAnalytics.info("{} : Success. Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
		}catch(Exception exception){
			LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName(), getRequestLogParams(request));
			LOG.error("Mapics Cost service Exception -> {}", exception);
			String errorMessage = String.format("%s failed to process. \n Reason: %s . \n Request: %s", getServiceName(), exception, getRequestLogParams(request));
			throw new ServiceException(new ErrorMessage(500, "MAPICS", getServiceName(), errorMessage, exception.getMessage(), null));
		}
		return response;
	}

	public Map<String, Object> mapRequest(CostRequestVO request) {
		Map<String,Object>  inputs  = new HashMap<String,Object>(10);
		inputs.put("ERPENV",  request.getEnvironment());
		inputs.put("opportunityProductId",  request.getOpportunityProductId());
		inputs.put("aNumber",  request.getaNumber());
		
		return inputs;
	}
	
	@Override
	public CostResponseVO mapResponse(List<Map<String,Object>> spOutputList){
		LOG.info("Mapping Price Response from SP");
		CostResponseVO response = new CostResponseVO();
		Map<String, Object> spOutput = spOutputList.get(0);
		response.setStandardCost(getBigDecimalValue(spOutput,"R#STDCOST").toString());
		
		return response;
	}
	
	
	@Override
	public void afterPropertiesSet() throws Exception {
		
	}

	@Override
	protected String getServiceName() {
		return WholeGoodsConstants.COST_SERVICE;
	}

	@Override
	protected String getRequestLogParams(CostRequestVO request) {
		return String.format("Erp: %s, ANumber: %s, opportunityProductId: %s", request.getEnvironment(), request.getaNumber(), request.getOpportunityProductId());
	}
	
	

}
