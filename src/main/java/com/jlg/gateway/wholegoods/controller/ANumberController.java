package com.jlg.gateway.wholegoods.controller;


import jakarta.validation.Valid;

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
import com.jlg.gateway.wholegoods.service.AnumberLookupService;
import com.jlg.gateway.wholegoods.vo.ANumberLookupRequestVO;
import com.jlg.gateway.wholegoods.vo.ANumberLookupResponseVO;

@RestController
public class ANumberController {
	private static Logger LOG = LoggerFactory.getLogger(ANumberController.class);
	
	@Autowired AnumberLookupService aNumberLookupService;
	/**
	 * 
	 * @api {post} https://apis-d.jlg.com/wholegoods/api/v1/aNumberLookup Lookup A# 
	 * @apiVersion 1.0.0
	 * @apiName A# Lookup Service 
	 * @apiGroup WholeGoods
	 * 
	 * @apiDescription This Service is used to lookup A#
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
	 * @apiParam {String} productCode Product code is a unique value derived from the ERP and used to track a machine through the manufacturing process. 
	 * @apiParam {String} configCode Configuration code is a concatenated array of option class codes that identifies the options and accessories that are associated with a machine. The configuration code is also referred to as the A# array. Jointly, the Paint Group Code and Configuration Code is associated with a corresponding A# derived from the ERP for a configured machine. 
	 * @apiParam {String} paintGroupCode Paint Group code is a concatenated array of special paint codes that identifies the special paint selections for a configured machine. Each position in the array is correlated with a specific area of the configured machine and identifies which special paint color that part of the machine should be painted. Jointly, the Paint Group Code and Configuration Code is associated with a corresponding A# derived from the ERP for a configured machine.
	 * @apiParamExample {json} Request-Example:
	 * {
		    "environment": "AA",
		    "productCode": "697",
		    "configCode": "VAL008TIR006STG011SPT019SPC001SEC001PNT001PLT010MKT019MDT015EGN033DRI012DCL038CTS003BMM008AXE011",
		    "paintGroupCode": "PAI111      PAI110PAI110      PAI110PAI110PAI110PAI110PAI110"
		}
	 * 
	 * @apiSuccessExample Success-Response:
	 * 	HTTP/1.1 200 OK
	 * {
	 * 		"aNumber": "A0120092",
	 * 		"standardCost": 63835.19
	 * }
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
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/aNumberLookup", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ANumberLookupResponseVO> lookupANumber(@Valid @RequestBody ANumberLookupRequestVO request) {
		LOG.info("Received lookupANumber request");
		
		ANumberLookupResponseVO response = aNumberLookupService.getCost(request);
		return new ResponseEntity<ANumberLookupResponseVO>(response, HttpStatus.OK);
	}
	
	
	
}
