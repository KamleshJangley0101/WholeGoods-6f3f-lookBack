package com.jlg.gateway.wholegoods.controller;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.ProsFileUploadResponseDTO;
import com.jlg.gateway.wholegoods.service.ProsService;

@RestController
public class ProsController {
	
	private static Logger LOG = LoggerFactory.getLogger(ProsController.class);
	
	@Autowired private ProsService prosService;

	/**
	 * 
	 * @api {post} https://apis-d.jlg.com/wholegoods/api/v1/pros-publish PROS publish 
	 * @apiVersion 1.0.0
	 * @apiName PROS Publish 
	 * @apiGroup WholeGoods
	 * 
	 * @apiDescription This Service is used upload file to PROS
	 * 
	 * @apiHeader {String} Authorization Users Unique Basic Authorization Key. Contact JLG dev resource for Dev/ Test and Prod credentials.
	 * @apiHeaderExample {json} Header-Example:
	 *     {
	 *       "Authorization": "Basic c3Npc2FwaTo2ND9wUk5QMkx1",
	 *     }
	 * 
	 * @apiParam {File} file XML file that you want to upload to PROS
	 *  
	 * @apiSuccessExample Success-Response:
	 * 	HTTP/1.1 200 OK
	 * 
	 * @apiError AuthenticationException Occurs when user enters invalid credentials
	 * @apiError ServiceException Occurs when user service is down 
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
	@Secured({WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/pros-publish", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<Void> prosPublish(@RequestParam("file") MultipartFile file) {
		LOG.info("Received request to publish file to PROS");
		
		prosService.uploadFile(file);
		return new ResponseEntity<Void>(HttpStatus.OK);
	}
	
	/**
	 * 
	 * @api {post} https://apis-d.jlg.com/wholegoods/api/v2/pros-publish PROS publish 
	 * @apiVersion 2.0.0
	 * @apiName PROS Publish 
	 * @apiGroup WholeGoods
	 * 
	 * @apiDescription This Service is used upload file to PROS
	 * 
	 * @apiHeader {String} Authorization Users Unique Basic Authorization Key. Contact JLG dev resource for Dev/ Test and Prod credentials.
	 * @apiHeaderExample {json} Header-Example:
	 *     {
	 *       "Authorization": "Basic c3Npc2FwaTo2ND9wUk5QMkx1",
	 *     }
	 * 
	 * @apiParam {File} file XML file that you want to upload to PROS
	 * @apiParam {Boolean} createVersion Parameter to decide if a new version need to be created or not
	 *  
	 * @apiSuccessExample Success-Response:
	 * 	HTTP/1.1 200 OK
	 * 
	 * @apiError AuthenticationException Occurs when user enters invalid credentials
	 * @apiError ServiceException Occurs when user service is down 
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
	@Secured({WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v2/pros-publish", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ProsFileUploadResponseDTO> prosPublishV2(@RequestParam("file") MultipartFile file, @RequestParam(defaultValue = "false") Boolean createVersion) throws IOException {
		LOG.info("Received request to publish file to PROS");
		
		ProsFileUploadResponseDTO response = prosService.uploadFileV2(file, createVersion);
		return new ResponseEntity<ProsFileUploadResponseDTO>(response, HttpStatus.OK);
	}
}
