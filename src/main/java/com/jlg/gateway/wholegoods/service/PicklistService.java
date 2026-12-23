package com.jlg.gateway.wholegoods.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jlg.gateway.wholegoods.controller.MachineController;
import com.jlg.gateway.wholegoods.dto.bom.BomNodeDTO;
import com.jlg.gateway.wholegoods.dto.picklist.PickListDbRequestDTO;
import com.jlg.gateway.wholegoods.dto.picklist.PickListDbResponseDTO;
import com.jlg.gateway.wholegoods.mapper.*;
import com.jlg.gateway.wholegoods.vo.PickListDbResponseVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistRequestDTO;
import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistResponseDTO;
import com.jlg.gateway.wholegoods.service.clients.IonClient;
import com.jlg.gateway.wholegoods.vo.PickListResponseVO;

import java.util.List;
import java.util.Map;

@Service
public class PicklistService {

	@Autowired IonClient ionClient;
	@Autowired PicklistRequestMapper picklistRequestMapper;
	@Autowired PicklistResponseMapper picklistResponseMapper;

	@Autowired
	PicklistNextSetRequestMapper picklistNextSetRequestMapper;
	@Autowired
	PicklistNextSetResponseMapper picklistNextSetResponseMapper;
	@Autowired
	PicklistDbResponseMapper picklistDbResponseMapper;
	@Autowired BomNestingService bomNestingService;

	@Autowired
	private Map<String, String> metaData;

	private static Logger LOG = LoggerFactory.getLogger(PicklistService.class);

	public PickListResponseVO getPicklist(String serialNumber, String version) {
		IonPicklistRequestDTO ionRequest = picklistRequestMapper.map(serialNumber);
		IonPicklistResponseDTO response = ionClient.getPicklistItems(ionRequest, version);
		return picklistResponseMapper.map(response);
	}

	public PickListResponseVO getPicklistNextSet(String sessionHandle, String workHandle, String version) {
		IonPicklistRequestDTO ionRequest = picklistNextSetRequestMapper.map(sessionHandle, workHandle);
		IonPicklistResponseDTO response = ionClient.getPicklistItems(ionRequest, version);
		return picklistNextSetResponseMapper.map(response);
	}

	public PickListDbResponseVO getPicklistFromDb(String serialNumber) {

		PickListDbRequestDTO ionRequest = new PickListDbRequestDTO();
		ionRequest.setEnv("AA");
		ionRequest.setSerialNumber(serialNumber);

		PickListDbResponseDTO ionResponse = ionClient.getPicklistItemsFromDb(ionRequest);
		return  picklistDbResponseMapper.map(ionResponse);
	}

	public List<BomNodeDTO > getPicklistFromDbNested(String serialNumber) {

		PickListDbRequestDTO ionRequest = new PickListDbRequestDTO();
		ionRequest.setEnv("AA");
		ionRequest.setSerialNumber(serialNumber);

		PickListDbResponseDTO ionResponse = ionClient.getPicklistItemsFromDb(ionRequest);
		PickListDbResponseVO response =  picklistDbResponseMapper.map(ionResponse);

		return bomNestingService.convertFromPickListDbResponse(response);
	}
}
