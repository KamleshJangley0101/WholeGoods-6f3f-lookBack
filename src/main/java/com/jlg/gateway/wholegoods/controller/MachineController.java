package com.jlg.gateway.wholegoods.controller;

import com.jlg.gateway.wholegoods.service.ProductRegistrationService;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient;
import com.jlg.gateway.wholegoods.dto.bom.BomNodeDTO;
import com.jlg.gateway.wholegoods.vo.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.machineSpec.MachineSpecResponseDTO;
import com.jlg.gateway.wholegoods.service.MachineLookupService;
import com.jlg.gateway.wholegoods.service.PicklistService;

import java.util.List;

@RestController
public class MachineController {

	private static Logger LOG = LoggerFactory.getLogger(MachineController.class);
	
	final MachineLookupService machineLookupService;
	final OracleServiceClient oracleServiceClient;
	final PicklistService picklistService;
	final ProductRegistrationService productRegistrationService;
	
	public MachineController(MachineLookupService machineLookupService, OracleServiceClient oracleServiceClient, PicklistService picklistService, ProductRegistrationService productRegistrationService) {
		super();
		this.machineLookupService = machineLookupService;
		this.oracleServiceClient = oracleServiceClient;
		this.picklistService = picklistService;
		this.productRegistrationService = productRegistrationService;
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.WHOLEGOODS_SHIPPENSBURG_API_GROUP_ROLE, WholeGoodsConstants.WHOLEGOODS_SYNAPSE_API_GROUP_ROLE, WholeGoodsConstants.SSIS_ADMIN_GROUP_ROLE, WholeGoodsConstants.APIM_ROLE})
	@RequestMapping(value = "/api/v1/getMachineSpecs", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<MachineSpecResponseDTO> getmachineSpecs(@RequestParam(name="uom", defaultValue = "METRIC", required=false) MachineSpecUomValue uom, @RequestParam(name="modelNumber", required=false) String modelNumber) {
		LOG.info("Received reuqest to retrieve Machine Specs. UOM : {}", uom.name());
		MachineSpecResponseDTO response = machineLookupService.getMachineSpecs(uom.name(), modelNumber);
		
		return new ResponseEntity<MachineSpecResponseDTO>(response, HttpStatus.OK);
	}
	
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE, WholeGoodsConstants.APIM_ROLE})
	@RequestMapping(value = "/api/v1/getMachineDetails/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<MachineDetailsResponse> getmachineDetailsBySerialNumber(@PathVariable("serialNumber") String serialNumber) {
		if(serialNumber != null){
			serialNumber = serialNumber.trim().toUpperCase();
		}
		LOG.info("Received Machine Details Lookup Request for SerialNumber : {}", serialNumber);
		MachineDetailsResponse response = machineLookupService.getMachineDetails(serialNumber);
		
		return new ResponseEntity<MachineDetailsResponse>(response, HttpStatus.OK);
	}

	@RequestMapping(value = "/api/v1/syncMachineDetails", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<Void> syncMachineDetailsToAtg(@Valid @RequestBody IonMachineDetailRequestVO request) {
		LOG.info("Received Sync MachineDetails To Atg  Request from ION for serial number : {}",request.getSerialNumber());
		oracleServiceClient. sendMachineDataToOle(request);
		return new ResponseEntity<>(HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_OPENAPI_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/getBasicMachineDetails/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<BasicMachineDetailsResponse> getBasicmachineDetailsBySerialNumber(@PathVariable("serialNumber") String serialNumber) {
		LOG.info("Received Basic Machine Details Lookup Request for SerialNumber : {}", serialNumber);
		BasicMachineDetailsResponse response = machineLookupService.getBasicMachineDetails(serialNumber);

		return new ResponseEntity<BasicMachineDetailsResponse>(response, HttpStatus.OK);
	}
	
	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/getPicklist/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PickListResponseVO> getParts(@PathVariable String serialNumber) {
		LOG.debug("Received Get Parts request for serial number : " + serialNumber);
		PickListResponseVO response = picklistService.getPicklist(serialNumber, "V1");
		
		return new ResponseEntity<PickListResponseVO>(response, HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v2/getPicklist/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PickListResponseVO> getPartsv2(@PathVariable String serialNumber) {
		LOG.debug("Received Get Parts request v2 for serial number : " + serialNumber);
		PickListResponseVO response = picklistService.getPicklist(serialNumber, "V2");

		return new ResponseEntity<PickListResponseVO>(response, HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v2/getPicklistNextSet/{sessionHandle}/{workHandle}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PickListResponseVO> getPartsNextSet(@PathVariable String sessionHandle, @PathVariable String workHandle) {
		LOG.debug("Received Get Parts next set request for sessionHandle : {} and workHandle : {}" + sessionHandle, workHandle);
		PickListResponseVO response = picklistService.getPicklistNextSet(sessionHandle, workHandle, "V2");

		return new ResponseEntity<PickListResponseVO>(response, HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v3/getPicklist/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<PickListDbResponseVO> getPartsv3(@PathVariable String serialNumber) {
		LOG.debug("Received Get Parts request v3 for serial number : " + serialNumber);
		PickListDbResponseVO response = picklistService.getPicklistFromDb(serialNumber);
		return new ResponseEntity<PickListDbResponseVO>(response, HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v4/getPicklist/{serialNumber}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<List<BomNodeDTO >> getPartsv4(@PathVariable String serialNumber) {
		LOG.debug("Received Get Parts request v4 for serial number : " + serialNumber);
		List<BomNodeDTO> response = picklistService.getPicklistFromDbNested(serialNumber);
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	@Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
	@RequestMapping(value = "/api/v1/registerProduct", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ProductRegistrationResponseVO> productRegistration(@Valid @RequestBody  ProductRegistrationVO productRegistrationVO) {
		LOG.info("Received Product Registration request v4 for Serial number :  {}, Model Number : {}" + productRegistrationVO.getSerialNumber(), productRegistrationVO.getModel());
		ProductRegistrationResponseVO response = productRegistrationService.registerProduct(productRegistrationVO);
		return new ResponseEntity<ProductRegistrationResponseVO>(response, HttpStatus.OK);
	}

}
