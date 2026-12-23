package com.jlg.gateway.wholegoods.controller;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.PartsManual;
import com.jlg.gateway.wholegoods.service.PvcLookupService;
import com.jlg.gateway.wholegoods.service.PvcLookupServiceV2;
import com.jlg.gateway.wholegoods.service.clients.MachineService;
import com.jlg.gateway.wholegoods.vo.PvcLookupRequestVO;
import com.jlg.gateway.wholegoods.vo.PvcLookupResponseV2VO;
import com.jlg.gateway.wholegoods.vo.PvcLookupResponseVO;

import jakarta.validation.Valid;

@RestController
public class PvcLookupController {
	private static Logger LOG = LoggerFactory.getLogger(PvcLookupController.class);
	private static final String ZERO = "0";

	@Autowired PvcLookupService pvcLookupService;
	@Autowired PvcLookupServiceV2 pvcLookupServiceV2;
	@Autowired MachineService machineService;
	
	/**
	 * 
	 * @api {post} https://apis-d.jlg.com/wholegoods/api/v1/pvcLookup PVC Lookup 
	 * @apiVersion 1.0.0
	 * @apiName PVC Lookup Service 
	 * @apiGroup WholeGoods
	 * 
	 * @apiDescription This Service is used for PVC lookup
	 * 
	 * @apiHeader {String} Authorization Users Unique Basic Authorization Key. Contact JLG dev resource for Dev/ Test and Prod credentials.
	 * @apiHeader {String} Content-Type Content type to access the service
	 * @apiHeaderExample {json} Header-Example:
	 *     {
	 *       "Authorization": "Basic Z2F0ZXdheWFdoTpnQHRfe0B5JDc4OQ==",
	 *       "Content-Type": "application/json"
	 *     }
	 * 
	 * @apiParam {String="AA","EE"} environment User environment is used to identify the ERP site in which cost should be associated with a configured machine.
	 * @apiParam {String} serialNumber Serial Number is a unique value derived from the ERP and used to track a machine through the manufacturing process. 
	 * @apiParamExample {json} Request-Example:
	 *  {
		    "environment": "AA",
		    "serialNumber": "0160100323"
		}
	 * 
	 * @apiSuccessExample Success-Response:
	 * 	HTTP/1.1 200 OK
	 * {
		    "pvcNumber": "2002",
		    "productCode": "C12",
		    "productDescription": "742_C12",
		    "modelNumber": "742",
		    "aItemNumber": "AC120251",
		    "actualShipmentDate": "0"
		}
	 * 
	 * @apiError BadRequestException Occurs when request data validation fails
	 * @apiError AuthenticationException Occurs when user enters invalid credentials
	 * @apiError ServiceException Occurs when user service is down 
	 * 
	 * @apiErrorExample BadRequestException:
	 *  HTTP/1.1 400 Bad Request
	 *  "httpStatus": 400,
	    "system": "GATEWAY_WHOLEGOODS",
	    "developerMessage": "Request Validation Failed",
	    "errors": [
	        {
	            "field": "environment",
	            "description": "valid values are AA/ EE"
	        },
	        {
	            "field": "environment",
	            "description": "environment cannot be null"
	        }
	    ]
	 *
	 ** @apiErrorExample AuthenticationException:
	 *  HTTP/1.1 401 Un Authorized
	 *  {
		    "httpStatus": 401,
		    "system": "GATEWAY_WHOLEGOODS",
		    "errors": [
		        {
		            "field": "",
		            "description": "Bad credentials"
		        }
		    ]
		}	
	 *
	 ** @apiErrorExample ServiceException:
	 * HTTP/1.1 500 Internal Server Error
	 *{
	    "httpStatus": 500,
	    "system": "GATEWAY_WHOLEGOODS",
	    "errors": [
	        {
	            "field": null,
	            "description": "Service is down"
	        }
	    ]
	  }			
	 */
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.FUTURUS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/pvcLookup", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PvcLookupResponseVO> lookupANumber(@Valid @RequestBody PvcLookupRequestVO request) {
		LOG.info("Received pvcLookup request");
		
		PvcLookupResponseVO response = pvcLookupService.lookup(request);
		PartsManual partsManual = machineService.getManualNumberbySerialNumber(request.getSerialNumber());
		// Per SE request, model and manualNumber will be set from the Parts-Serial database.
		if(StringUtils.isNotBlank(partsManual.getManual())) 
		{
			response.setManualNumber(partsManual.getManual());
			response.setModelNumber(partsManual.getModel());
		}
		if(StringUtils.isBlank(response.getProductCode())) { response.setProductCode(ZERO); }
		response.setSerialNumber(request.getSerialNumber());
		return new ResponseEntity<PvcLookupResponseVO>(response, HttpStatus.OK);
	}
	
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.FUTURUS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v2/pvcLookup", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PvcLookupResponseV2VO> lookupANumberWithEquipmentType(@Valid @RequestBody PvcLookupRequestVO request) {
		LOG.info("Received pvcLookup request v2");
		
		PvcLookupResponseV2VO response = pvcLookupServiceV2.lookup(request);
		return new ResponseEntity<PvcLookupResponseV2VO>(response, HttpStatus.OK);
	}
}
