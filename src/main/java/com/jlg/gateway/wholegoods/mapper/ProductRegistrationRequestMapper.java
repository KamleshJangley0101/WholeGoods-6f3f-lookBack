package com.jlg.gateway.wholegoods.mapper;

import com.jlg.gateway.wholegoods.dto.picklist.IonPicklistRequestDTO;
import com.jlg.gateway.wholegoods.dto.picklist.PqlElements;
import com.jlg.gateway.wholegoods.dto.picklist.SystemLinkRequest;
import com.jlg.gateway.wholegoods.dto.productRegistration.IonProductRegistrationDTO;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegSystemLinkRequest;
import com.jlg.gateway.wholegoods.vo.ProductRegistrationVO;
import org.springframework.stereotype.Service;

@Service
public class ProductRegistrationRequestMapper  implements Mapper<ProductRegistrationVO, IonProductRegistrationDTO>{

    @Override
    public IonProductRegistrationDTO map(ProductRegistrationVO requestVO) {
        IonProductRegistrationDTO requestDTO = new IonProductRegistrationDTO();
        requestDTO.setSystemLink(getSystemLink(requestVO));
        return requestDTO;
    }

    private ProductRegSystemLinkRequest getSystemLink(ProductRegistrationVO requestVO) {
        ProductRegSystemLinkRequest systemLink = new ProductRegSystemLinkRequest();

        PqlElements pqe = new PqlElements();
        pqe.setPrefix("<![CDATA[");
        pqe.setSuffix("]]>");

        systemLink.setCdata(pqe);

        systemLink.setMethod("createAftermarketProductRegistration");
        systemLink.setSessionHandle("");
        systemLink.setMachineOwnerFormId(requestVO.getMachineOwnerFormId());
        systemLink.setBrandId(requestVO.getBrandId());
        systemLink.setMake(requestVO.getMake());
        systemLink.setModel(requestVO.getModel());
        systemLink.setSerialNumber(requestVO.getSerialNumber());
        systemLink.setMastCarriageSerialNumber(requestVO.getMastCarriageSerialNumber());
        systemLink.setPlatformSerialNumber(requestVO.getPlatformSerialNumber());
        systemLink.setPowerPackSerialNumber(requestVO.getPowerPackSerialNumber());
        systemLink.setFastChargerSerialNumber(requestVO.getFastChargerSerialNumber());
        systemLink.setVinPin(requestVO.getVinPin());
        systemLink.setAccountHolderContactName(requestVO.getAccountHolderContactName());
        systemLink.setAccountHolderCompanyName(requestVO.getAccountHolderCompanyName());
        systemLink.setAccountHolderAddress1(requestVO.getAccountHolderAddress1());
        systemLink.setAccountHolderAddress2(requestVO.getAccountHolderAddress2());
        systemLink.setAccountHolderAddress3(requestVO.getAccountHolderAddress3());
        systemLink.setAccountHolderCity(requestVO.getAccountHolderCity());
        systemLink.setAccountHolderCountryCode(requestVO.getAccountHolderCountryCode());
        systemLink.setAccountHolderStateProvinceCode(requestVO.getAccountHolderStateProvinceCode());
        systemLink.setAccountHolderPostalCode(requestVO.getAccountHolderPostalCode());
        systemLink.setAccountHolderPhone(requestVO.getAccountHolderPhone());
        systemLink.setAccountHolderFax(requestVO.getAccountHolderFax());
        systemLink.setAccountHolderEmailAddress(requestVO.getAccountHolderEmailAddress());
        systemLink.setProductOwnerContactName(requestVO.getProductOwnerContactName());
        systemLink.setProductOwnerCompanyName(requestVO.getProductOwnerCompanyName());
        systemLink.setProductOwnerAddress1(requestVO.getProductOwnerAddress1());
        systemLink.setProductOwnerAddress2(requestVO.getProductOwnerAddress2());
        systemLink.setProductOwnerAddress3(requestVO.getProductOwnerAddress3());
        systemLink.setProductOwnerCity(requestVO.getProductOwnerCity());
        systemLink.setProductOwnerCountryCode(requestVO.getProductOwnerCountryCode());
        systemLink.setProductOwnerStateProvinceCode(requestVO.getProductOwnerStateProvinceCode());
        systemLink.setProductOwnerPostalCode(requestVO.getProductOwnerPostalCode());
        systemLink.setProductOwnerPhone(requestVO.getProductOwnerPhone());
        systemLink.setProductOwnerFax(requestVO.getProductOwnerFax());
        systemLink.setProductOwnerEmailAddress(requestVO.getProductOwnerEmailAddress());
        systemLink.setWarrantyRegistrationDate(requestVO.getWarrantyRegistrationDate());
        systemLink.setDeliveryDateToDistributor(requestVO.getDeliveryDateToDistributor());
        systemLink.setNewMachineDeliveredSafeOperatingCondition(requestVO.getNewMachineDeliveredSafeOperatingCondition());
        systemLink.setSafetyOperationVideosReceived(requestVO.getSafetyOperationVideosReceived());
        systemLink.setStarPlacardReviewed(requestVO.getStarPlacardReviewed());
        systemLink.setMileage(requestVO.getMileage());
        systemLink.setModifiedBy(requestVO.getModifiedBy());
        systemLink.setChassisMounted(requestVO.getChassisMounted());
        systemLink.setOemWarranty(requestVO.getOemWarranty());
        systemLink.setOptInfoREmail(requestVO.getOptInfoREmail());
        systemLink.setOwnerUpdated(requestVO.getOwnerUpdated());
        systemLink.setWarrantyDatesUpdated(requestVO.getWarrantyDatesUpdated());
        systemLink.setShipDate(requestVO.getShipDate());
        systemLink.setCustomerNumber(requestVO.getCustomerNumber());
        systemLink.setConsent(requestVO.getConsent());
        systemLink.setOperationSafetyPredeliverySafeOperating(requestVO.getOperationsafetyPredeliverySafeOperating());
        systemLink.setOperationSafetyManualReceived(requestVO.getOperationSafetyManualReceived());

        return systemLink;
    }
}
