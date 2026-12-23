package com.jlg.gateway.wholegoods.controller;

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
import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorRequestDTO;
import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorResponseDTO;
import com.jlg.gateway.wholegoods.service.DealerlocatorService;

import jakarta.validation.Valid;

@RestController
public class DealerLocatorController {

	private static Logger LOG = LoggerFactory.getLogger(DealerLocatorController.class);
	
	@Autowired DealerlocatorService dealerlocatorService;
	
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/dealerlocator", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<DealerLocatorResponseDTO[]> lookupANumber(@Valid @RequestBody DealerLocatorRequestDTO request) {
		LOG.info("Received Dealer locator request");
		
		DealerLocatorResponseDTO[] response = dealerlocatorService.getDealerLocations(request);
		return new ResponseEntity<DealerLocatorResponseDTO[]>(response, HttpStatus.OK);
	}
	
}
