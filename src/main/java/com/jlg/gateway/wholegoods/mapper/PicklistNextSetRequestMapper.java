package com.jlg.gateway.wholegoods.mapper;

import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistRequestDTO;
import com.jlg.gateway.wholegoods.dto.picklist.PqlElements;
import com.jlg.gateway.wholegoods.dto.picklist.SystemLinkRequest;
import org.springframework.stereotype.Service;

@Service
public class PicklistNextSetRequestMapper {

    public IonPicklistRequestDTO map(String sessionHandle, String workHandle) {
        IonPicklistRequestDTO request = new IonPicklistRequestDTO();
        request.setSystemLink(getSystemLink(sessionHandle, workHandle));

        return request;
    }

    private SystemLinkRequest getSystemLink(String sessionHandle, String workHandle) {
        SystemLinkRequest systemLink = new SystemLinkRequest();
        systemLink.setMethod("getPLNext");
        systemLink.setSessionHandle(sessionHandle);
        systemLink.setWorkHandle(workHandle);

        PqlElements pqe = new PqlElements();
        pqe.setPrefix("<![CDATA[");
        pqe.setSuffix("]]>");

        systemLink.setPqlElements(pqe);
        return systemLink;
    }
}
