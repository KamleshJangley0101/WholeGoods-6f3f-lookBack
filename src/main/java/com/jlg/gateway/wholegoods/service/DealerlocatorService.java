package com.jlg.gateway.wholegoods.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorRequestDTO;
import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorResponseDTO;
import com.jlg.gateway.wholegoods.service.clients.SalesForceClient;

@Service
public class DealerlocatorService {

	@Autowired SalesForceClient salesForceClient;
	
	public DealerLocatorResponseDTO[] getDealerLocations(DealerLocatorRequestDTO  request) {
		if (request.isAgLocationsOnly()) {
			return salesForceClient.getAGDealerLocations(request);
		}else {
			return salesForceClient.getDealerLocations(request);
		}
	}
}
