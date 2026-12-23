package com.jlg.gateway.wholegoods.mapper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.service.clients.IonClient;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.dto.picklist.DomainEntity;
import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistResponseDTO;
import com.jlg.gateway.wholegoods.dto.picklist.Property;
import com.jlg.gateway.wholegoods.vo.PickListResponseVO;


@Service
public class PicklistResponseMapper implements Mapper<IonPicklistResponseDTO, PickListResponseVO> {
	private static final Logger LOG = LoggerFactory.getLogger(PicklistResponseMapper.class);

	@Autowired
	private Map<String, String> metaData;
	
	@Override
	public PickListResponseVO map(IonPicklistResponseDTO input) {
		PickListResponseVO response = new PickListResponseVO();
		String path = "";
		String value = "";
		
		List<Map<String, String>> parts = new ArrayList<>();
		Map<String, String> partsResponse = null;
		if(input.getSystemLinkResponse() != null && input.getSystemLinkResponse().getPartsListResponse() != null &&
				input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse() != null &&
				!input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse().isActionSucceeded()){
			throw new ServiceException(
					new ErrorMessage(500, "ION", "ION_GET_PICKLIST_SERVICE", "ION returned error response",
							"Service failed to process the request. ION returned error response.", null));
		}

		if(input.getSystemLinkResponse() != null && input.getSystemLinkResponse().getPartsListResponse() != null &&
				input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse() != null &&
						input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse().getDomainEntities() != null) {
			response.setSessionHandle(input.getSystemLinkResponse().getPartsListResponse().getSessionHandle());
			response.setWorkHandle(input.getSystemLinkResponse().getPartsListResponse().getWorkHandle());
			response.setHasMoreResults(input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse().isMoreResults());
			for(DomainEntity domainEntity :  input.getSystemLinkResponse().getPartsListResponse().getQueryListResponse().getDomainEntities()) {

				partsResponse = new HashMap<String, String>();
				for(Property property : domainEntity.getProperties()) {
					path = property.getPath();
					value = property.getValue();
					if(metaData.get(path) != null) {
						partsResponse.put(metaData.get(path), value);
					}
				}
				if(!partsResponse.isEmpty()) {
					parts.add(partsResponse);
				}
			}
		}
		response.setParts(parts);
		return response;
	}
	
	
}
