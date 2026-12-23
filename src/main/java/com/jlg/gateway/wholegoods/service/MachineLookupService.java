package com.jlg.gateway.wholegoods.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.net.ssl.SSLException;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.vo.BasicMachineDetailsResponse;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.jlg.gateway.wholegoods.controller.MachineSpecUomValue;
import com.jlg.gateway.wholegoods.dto.machineSpec.MachineSpec;
import com.jlg.gateway.wholegoods.dto.machineSpec.MachineSpecResponseDTO;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import com.jlg.gateway.wholegoods.vo.MachineDetailsResponse;
import com.jlg.gateway.wholegoods.vo.MachineLookupRequest;

import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class MachineLookupService {

    private static final Logger LOG = LoggerFactory.getLogger(MachineLookupService.class);
    final WebClient boomiWebClient;
    final WebClient windchillWebClient;

    @Value("${boomi.host}")
    private String boomiHost;
    @Value("${boomi.auth}")
    private String boomiAuth;
    @Value("${boomi.session.handle}")
    private String boomiSessionHandle;

    @Value("${boomi.machine.lookup.url}")
    private String machineLookupUrl;

    @Value("${windchill.machine.specs.url}")
    private String windchillMachineSpecsUrl;
    @Value("${windchill.machine.specs.imperial.username}")
    private String windchillMachineSpecsImperialUser;
    @Value("${windchill.machine.specs.imperial.password}")
    private String windchillMachineSpecsImperialPassword;
    @Value("${windchill.machine.specs.metric.username}")
    private String windchillMachineSpecsMetricUser;
    @Value("${windchill.machine.specs.metric.password}")
    private String windchillMachineSpecsMetricPassword;
    
    @Autowired
    public MachineLookupService(WebClientFactory webClientFactory) throws SSLException {
        super();
        this.boomiWebClient = webClientFactory.createBoomiWebClient();
        this.windchillWebClient = webClientFactory.createWindchillWebClient();
    }


    public MachineDetailsResponse getMachineDetails(String serialNumber) {
        LOG.info("Calling Boomi to get Machine Details for Serial Number : {}", serialNumber);
        LOG.info("Boomi URL : {}", machineLookupUrl);
        MachineLookupRequest request = new MachineLookupRequest(serialNumber);
        request.setSessionHandle(boomiSessionHandle);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.add("Authorization", String.format("Basic %s", boomiAuth));
        MachineDetailsResponse response = null;
        try {

            response = boomiWebClient.post().uri(machineLookupUrl).contentType(MediaType.APPLICATION_JSON)
                    .headers(h -> h.addAll(headers)).body(Mono.just(request), MachineLookupRequest.class)
                    .exchangeToMono(res -> {
                        var statusCode = res.statusCode().value();
                        if (HttpStatus.valueOf(statusCode).is4xxClientError()) {
                            LOG.error("Boomi did not return machine details for serial number -> {}.", serialNumber);
                            String errorMessage = String.format("No data found for given serial number : {}", serialNumber);
                            throw new BadRequestException(new ErrorMessage(statusCode, "Boomi", "GetMachineDetails", errorMessage,
                                    "No data found for given serialNumber", null));
                        } else {
                            return res.bodyToMono(MachineDetailsResponse.class);
                        }
                    }).block();
            boomiSessionHandle = Objects.requireNonNull(response).getSessionHandle();
            LOG.info("Boomi successfully returned machine details for SerialNumber: {}", serialNumber);
            return response;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
                LOG.error("Error retrieving machine details for serial number : {}. Error : {}", serialNumber, e);
                String errorMessage = "Error retrieving Machine details";
                throw new ServiceException(
                        new ErrorMessage(500, "Boomi", "GetMachineDetails", errorMessage, e.getMessage(), null));
        }
    }

    public BasicMachineDetailsResponse getBasicMachineDetails(String serialNumber) {
        LOG.info("Calling Boomi to get Basic Machine Details for Serial Number : {}", serialNumber);
        LOG.info("Boomi URL : {}", machineLookupUrl);
        MachineLookupRequest request = new MachineLookupRequest(serialNumber);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.add("Authorization", String.format("Basic %s", boomiAuth));
        BasicMachineDetailsResponse response = null;
        try {

            response = boomiWebClient.post().uri(machineLookupUrl).contentType(MediaType.APPLICATION_JSON)
                    .headers(h -> h.addAll(headers)).body(Mono.just(request), MachineLookupRequest.class)
                    .exchangeToMono(res -> {
                        var statusCode = res.statusCode().value();
                        if (HttpStatus.valueOf(statusCode).is4xxClientError()) {
                            LOG.error("Boomi did not return basic machine details for serial number -> {}.", serialNumber);
                            String errorMessage = String.format("No data found for given serial number : {}", serialNumber);
                            throw new BadRequestException(new ErrorMessage(statusCode, "Boomi", "GetBasicMachineDetails", errorMessage,
                                    "No data found for given serialNumber", null));
                        } else {
                            return res.bodyToMono(BasicMachineDetailsResponse.class);
                        }
                    }).block();

            LOG.info("Boomi successfully returned basic machine details for SerialNumber: {}", serialNumber);
            return response;
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            LOG.error("Error retrieving basic machine details for serial number : {}. Error : {}", serialNumber, e);
            String errorMessage = "Error retrieving Basic Machine details";
            throw new ServiceException(
                    new ErrorMessage(500, "Boomi", "GetBasicMachineDetails", errorMessage, e.getMessage(), null));
        }
    }

    public MachineSpecResponseDTO getMachineSpecs(String uom, String modelNumber) {
        boolean modelProvided = !StringUtils.isAllBlank(modelNumber);

        // Always check Universal specs first.
        LOG.info("Retrieving Universal Machine Specs. model : {}, uom : {}", modelNumber, uom);
        MachineSpecResponseDTO universalResponse = getUniversalMachineSpecs(uom, modelNumber);
        boolean universalHasData = hasSpecs(universalResponse);

        if (modelProvided) {
            // Model provided: prefer Universal; if not found, fall back to the requested (or default) uom.
            if (universalHasData) {
                LOG.info("Returning {} Universal Machine Specs for model {}.", universalResponse.getMachineSpecs().size(), modelNumber);
                return universalResponse;
            }
            LOG.info("Universal Machine Specs not available for model {}. Falling back to {} specs.", modelNumber, uom);
            MachineSpecResponseDTO uomFallbackResponse = getMachineSpecsByUom(uom, modelNumber);
            LOG.info("Returning {} {} fallback specs for model {}.",
                    hasSpecs(uomFallbackResponse) ? uomFallbackResponse.getMachineSpecs().size() : 0, uom, modelNumber);
            return uomFallbackResponse;
        }

        // Model not provided: combine Universal specs with the requested (or default) uom specs.
        LOG.info("Model number not provided. Combining Universal specs with uom {} specs.", uom);
        MachineSpecResponseDTO uomResponse = getMachineSpecsByUom(uom, modelNumber);
        return combineMachineSpecs(universalResponse, uomResponse);
    }

    /**
     * Queries Windchill for machine specs of the given unit system derived from {@code uom}
     * (IMPERIAL -> Imperial, METRIC -> Metric, otherwise Universal), optionally filtered by model number.
     */
    private MachineSpecResponseDTO getMachineSpecsByUom(String uom, String modelNumber) {
        String unitSystem = "Universal";
        String authString = windchillMachineSpecsMetricUser + ":" + windchillMachineSpecsMetricPassword;
        if (uom.equalsIgnoreCase(MachineSpecUomValue.IMPERIAL.name())) {
            authString = windchillMachineSpecsImperialUser + ":" + windchillMachineSpecsImperialPassword;
            unitSystem = "Imperial";
        } else if (uom.equalsIgnoreCase(MachineSpecUomValue.METRIC.name())) {
            authString = windchillMachineSpecsMetricUser + ":" + windchillMachineSpecsMetricPassword;
            unitSystem = "Metric";
        }

        String requestUrl = windchillMachineSpecsUrl + "/PTC.DocMgmt.MachineSpec?$filter=NativeUnitSystem/Value eq '" + unitSystem + "'";
        if (!StringUtils.isAllBlank(modelNumber)) {
            requestUrl = requestUrl + " and ModelNumber eq '" + modelNumber + "'";
        }
        LOG.info("Calling Windchill to get {} Machine Specs. URL : {}", unitSystem, requestUrl);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Basic " + Base64.encodeBase64String(authString.getBytes()));
        headers.add("Prefer", "odata.maxpagesize=2000");
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);

        try {
            ResponseEntity<MachineSpecResponseDTO> response = windchillWebClient.get().uri(requestUrl)
                    .headers(h -> h.addAll(headers)).retrieve()
                    .toEntity(MachineSpecResponseDTO.class).block();

            LOG.info("Windchill successfully returned {} machine specs", unitSystem);
            return response.getBody();
        } catch (Exception e) {
            if (e instanceof WebClientResponseException) {
                LOG.info("Windchill returned no {} machine specs (Error Code : {}). Returning empty response.", unitSystem, ((WebClientResponseException) e).getStatusCode());
                return new MachineSpecResponseDTO();
            } else {
                LOG.error("Error retrieving machine specs from windchill. Error : {}", e.getMessage());
                String errorMessage = "Error retrieving Machine Specs";
                throw new ServiceException(
                        new ErrorMessage(500, "Windchill", "GetMachineSpecs", errorMessage, e.getMessage(), null));
            }
        }
    }

    /** Returns true when the response contains at least one machine spec. */
    private boolean hasSpecs(MachineSpecResponseDTO response) {
        return response != null
                && response.getMachineSpecs() != null
                && !response.getMachineSpecs().isEmpty();
    }

    /**
     * Combines two machine spec responses into one, appending the specs from {@code additional}
     * onto {@code base}. Either argument may be null or empty.
     */
    private MachineSpecResponseDTO combineMachineSpecs(MachineSpecResponseDTO base, MachineSpecResponseDTO additional) {
        MachineSpecResponseDTO combined = base != null ? base : additional;
        if (combined == null) {
            return null;
        }
        List<MachineSpec> combinedSpecs = new ArrayList<>();
        if (hasSpecs(base)) {
            combinedSpecs.addAll(base.getMachineSpecs());
        }
        if (hasSpecs(additional)) {
            combinedSpecs.addAll(additional.getMachineSpecs());
        }
        combined.setMachineSpecs(combinedSpecs);
        return combined;
    }
    public MachineSpecResponseDTO getUniversalMachineSpecs(String uom, String modelNumber) {
        LOG.info("Calling Windchill to get Universal Machine Specs");
        String modelFilter = " and ModelNumber eq '"+ modelNumber + "'";
        String updatedWindchillMachineSpecsUrl = windchillMachineSpecsUrl + "/PTC.DocMgmt.MachineSpec?$filter=NativeUnitSystem/Value eq 'Universal'";
        LOG.info("Windchill URL : {}", updatedWindchillMachineSpecsUrl);
        HttpHeaders headers = new HttpHeaders();

        String authString = windchillMachineSpecsMetricUser + ":" + windchillMachineSpecsMetricPassword;
        if(uom.equalsIgnoreCase(MachineSpecUomValue.IMPERIAL.name())) {
            authString =  windchillMachineSpecsImperialUser + ":" + windchillMachineSpecsImperialPassword;
        }
        if(!StringUtils.isAllBlank(modelNumber)){
            updatedWindchillMachineSpecsUrl = updatedWindchillMachineSpecsUrl + modelFilter;
        }
        String authToken = Base64.encodeBase64String(authString.getBytes());

        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Basic "+authToken);
        headers.add("Prefer", "odata.maxpagesize=2000");
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);
        ResponseEntity<MachineSpecResponseDTO> response = null;
        try {

            response = windchillWebClient.get().uri(updatedWindchillMachineSpecsUrl)
                    .headers(h -> h.addAll(headers)).retrieve()
                    .toEntity(MachineSpecResponseDTO.class).block();

            LOG.info("Windchill successfully returned Universal machine specs");
            return response.getBody();
        } catch (Exception e) {
            if (e instanceof WebClientResponseException) {
                LOG.info("Windchill returned no Universal machine specs (Error Code : {}). Returning empty response.", ((WebClientResponseException) e).getStatusCode());
                return new MachineSpecResponseDTO();
            } else {
                LOG.error("Error retrieving Universal machine specs from windchill. Error : {}", e.getMessage());
                String errorMessage = "Error retrieving Machine Specs";
                throw new ServiceException(
                        new ErrorMessage(500, "Windchill", "GetMachineSpecs", errorMessage, e.getMessage(), null));
            }
        }
    }
}
