package com.jlg.gateway.wholegoods.mapper;

import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistRequestDTO;
import com.jlg.gateway.wholegoods.dto.picklist.PqlElements;
import com.jlg.gateway.wholegoods.dto.picklist.SystemLinkRequest;

@Service
public class PicklistRequestMapper implements Mapper<String, IonPicklistRequestDTO>{

	@Override
	public IonPicklistRequestDTO map(String serialNumber) {
		IonPicklistRequestDTO request = new IonPicklistRequestDTO();
		request.setSystemLink(getSystemLink(serialNumber));
		
		return request;
	}

	private SystemLinkRequest getSystemLink(String serialNumber) {
		SystemLinkRequest systemLink = new SystemLinkRequest();
		systemLink.setMethod("getPL");
		systemLink.setSerialNumber(serialNumber);
		
		PqlElements pqe = new PqlElements();
		pqe.setPrefix("<![CDATA[");
		pqe.setSuffix("]]>");
		
		systemLink.setPqlElements(pqe);
		return systemLink;
	}
}
