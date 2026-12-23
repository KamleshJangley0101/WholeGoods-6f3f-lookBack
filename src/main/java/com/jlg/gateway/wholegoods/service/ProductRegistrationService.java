package com.jlg.gateway.wholegoods.service;

import com.jlg.gateway.wholegoods.dto.productRegistration.IonProductRegistrationDTO;
import com.jlg.gateway.wholegoods.mapper.ProductRegistrationRequestMapper;
import com.jlg.gateway.wholegoods.mapper.ProductRegistrationResponseMapper;
import com.jlg.gateway.wholegoods.service.clients.IonClient;
import com.jlg.gateway.wholegoods.vo.ProductRegistrationResponseVO;
import com.jlg.gateway.wholegoods.vo.ProductRegistrationVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ProductRegistrationService {

    @Autowired
    IonClient ionClient;

    @Autowired
    ProductRegistrationRequestMapper productRegistrationRequestMapper;

    @Autowired
    ProductRegistrationResponseMapper productRegistrationResponseMapper;

    private static Logger LOG = LoggerFactory.getLogger(ProductRegistrationService.class);

    public ProductRegistrationResponseVO registerProduct(ProductRegistrationVO productRegistrationVO) {
        LOG.info("Received request to register product. Serial Number : {}, Model Number : {}", productRegistrationVO.getSerialNumber(), productRegistrationVO.getModel());
        IonProductRegistrationDTO ionRequest = productRegistrationRequestMapper.map(productRegistrationVO);
        String ionResponse = ionClient.registerProduct(ionRequest);
        return productRegistrationResponseMapper.map(ionResponse);
    }
}
