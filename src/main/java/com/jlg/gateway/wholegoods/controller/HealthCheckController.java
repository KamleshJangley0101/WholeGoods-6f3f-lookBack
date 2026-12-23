package com.jlg.gateway.wholegoods.controller;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.service.HealthCheckService;
import com.jlg.gateway.wholegoods.service.MachineLookupService;
import com.jlg.gateway.wholegoods.vo.HealthCheckResponseVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


/**
 * This Service is used to perform a health check on downstream backend services.
 *
 * @api {GET} /checkHealth Check Health
 * @apiVersion 1.0.0
 * @apiName WholeGoods Health Check Service
 * @apiDescription Used to check the health of the Boomi service. More services to be added.
 * @apiSuccessExample Success-Response: HTTP/1.1 200 OK
 * [
 *   { "service": "Boomi", "available": "true" }
 * ]
 */
@RestController
public class HealthCheckController {

    private static final Logger LOG = LoggerFactory.getLogger(HealthCheckController.class);

    @Autowired
    MachineLookupService machineLookupService;

    @Autowired
    HealthCheckService healthCheckService;
    @Secured({WholeGoodsConstants.WHOLEGOODS_ADMIN_GROUP_ROLE})
    @RequestMapping(value = "/checkHealth", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<List<HealthCheckResponseVO>> checkHealth() {

        List<HealthCheckResponseVO> responseList = healthCheckService.checkAllHealthEndpoints();
        return new ResponseEntity<>(responseList, HttpStatus.OK);

    }
}
