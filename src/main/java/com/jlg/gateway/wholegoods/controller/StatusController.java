package com.jlg.gateway.wholegoods.controller;

import com.jlg.gateway.core.annotation.NoLogging;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;

@RestController
@RequestMapping("/status")
@NoLogging
public class StatusController {

	@RequestMapping(method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	//@Secured({"ROLE_MFG","ROLE_3PL"})
	//@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.FUTURUS_ADMIN_GROUP_ROLE})
	public @ResponseBody ResponseEntity<String> gatewayHome(){
		String  response = "{\"status\": \"OK\"}";
		
		return new ResponseEntity<String>(response, HttpStatus.OK);
	}
}
