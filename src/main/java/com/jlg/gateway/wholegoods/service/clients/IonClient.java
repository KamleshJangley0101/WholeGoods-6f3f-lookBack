package com.jlg.gateway.wholegoods.service.clients;

import java.util.Objects;

import javax.net.ssl.SSLException;

import com.jlg.gateway.wholegoods.dto.picklist.*;
import com.jlg.gateway.wholegoods.dto.productRegistration.IonProductRegistrationDTO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.jlg.gateway.wholegoods.configuration.WholegoodsCache;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;

import reactor.core.publisher.Mono;

@Service
public class IonClient  {

    protected static final Logger LogAnalytics = LoggerFactory.getLogger("analytics");
    private static final Logger LOG = LoggerFactory.getLogger(IonClient.class);
    final WebClient webClient;

    @Value("${ion.host}")
    private String ionHost;
    @Value("${ion.port}")
    private String ionPort;
    @Value("${ion.token.url}")
    private String tokenUrl;
    @Value("${ion.picklist.url}")
    private String picklistUrl;
    @Value("${ion.token.username}")
    private String tokenUsername;
    @Value("${ion.token.password}")
    private String tokenPassword;
    @Value("${ion.token.clientId}")
    private String tokenClientId;
    @Value("${ion.token.clientSecret}")
    private String tokenClientSecret;

    @Autowired
    private WholegoodsCache wholegoodsCache;

    @Autowired
    public IonClient(WebClientFactory webClientFactory) throws SSLException {
        super();
        this.webClient = webClientFactory.createIonWebClient();
    }

    public IonTokenResponse getToken() {
        IonTokenResponse tokenResponse = null;
        try {
            LOG.info("Invoke ION for token with password grant");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
            map.add("grant_type", "password");
            map.add("username", tokenUsername);
            map.add("password", tokenPassword);
            map.add("client_id", tokenClientId);
            map.add("client_secret", tokenClientSecret);

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<MultiValueMap<String, String>>(map,
                    headers);

            String url = ionHost + tokenUrl;
            ResponseEntity<IonTokenResponse> response = webClient.post().uri(url).body(BodyInserters.fromFormData(map)).headers(h -> h.addAll(headers))
                    .retrieve().toEntity(IonTokenResponse.class).block();

            tokenResponse = Objects.requireNonNull(response.getBody());
            LOG.info("Response from ION token service - Access Token: {}, Refresh Token available: {}",
                    tokenResponse.getAccessToken(), tokenResponse.getRefreshToken() != null);
        } catch (Exception exception) {
            LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName("ION_TOKEN_SERVICE"));
            String mesg = exception.getMessage();
            LOG.error("ION Token Error : {}", mesg);
            throw new ServiceException(new ErrorMessage(500, "ION", getFormattedServiceName("ION_TOKEN_SERVICE"), mesg,
                    "Service failed to process the request", null));
        }
        return tokenResponse;
    }

    public IonTokenResponse refreshToken(String refreshToken) {
        IonTokenResponse tokenResponse = null;
        try {
            LOG.info("Invoke ION for token with refresh_token grant");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.add("refresh_token", refreshToken);

            MultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
            map.add("grant_type", "refresh_token");
            map.add("refresh_token", refreshToken);
            map.add("client_id", tokenClientId);
            map.add("client_secret", tokenClientSecret);

            String url = ionHost + tokenUrl;
            ResponseEntity<IonTokenResponse> response = webClient.post().uri(url)
                    .body(BodyInserters.fromFormData(map))
                    .headers(h -> h.addAll(headers))
                    .retrieve()
                    .toEntity(IonTokenResponse.class)
                    .block();

            tokenResponse = Objects.requireNonNull(response.getBody());
            LOG.info("Successfully refreshed ION token - New Access Token: {}, New Refresh Token available: {}",
                    tokenResponse.getAccessToken(), tokenResponse.getRefreshToken() != null);
        } catch (Exception exception) {
            LogAnalytics.info("{} : Fail   . Request -> {} ", getFormattedServiceName("ION_REFRESH_TOKEN_SERVICE"));
            String mesg = exception.getMessage();
            LOG.error("ION Refresh Token Error : {}", mesg);
            throw new ServiceException(new ErrorMessage(500, "ION", getFormattedServiceName("ION_REFRESH_TOKEN_SERVICE"), mesg,
                    "Service failed to refresh the token", null));
        }
        return tokenResponse;
    }

    public IonPicklistResponseDTO getPicklistItems(IonPicklistRequestDTO partsRequest, String version) {
        IonPicklistResponseDTO pickListResponse = null;
        ResponseEntity<IonPicklistResponseDTO> response = null;
        try {
            LOG.info("Invoke ION to get parts for serial number : {}", partsRequest.getSystemLink().getSerialNumber());
            String url = ionHost + ":" + ionPort + picklistUrl;
            if(StringUtils.isBlank(partsRequest.getSystemLink().getSerialNumber())){
                url = url.replace("partsList", "partsListNext");
            }else if("V1".equalsIgnoreCase(version)){
                url = url.replace("partsList", "partsListc");
            }
            LOG.info("Invoke ION URL : {}", url);
            HttpHeaders headers = new HttpHeaders();
            IonTokenResponse tokenResponse = wholegoodsCache.getIonTokenResponse("ION");
            headers.add("Authorization", "Bearer " + tokenResponse.getAccessToken());

            response = webClient.post().uri(url).body(Mono.just(partsRequest), IonPicklistRequestDTO.class)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(IonPicklistResponseDTO.class).block();
            pickListResponse = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("ION Token Expired. Attempting to refresh token");
                try {
                    // Try to refresh using refresh token
                    IonTokenResponse currentTokenResponse = wholegoodsCache.getIonTokenResponse("ION");
                    if (currentTokenResponse != null && StringUtils.isNotBlank(currentTokenResponse.getRefreshToken())) {
                        LOG.info("Using refresh token to get new access token");
                        IonTokenResponse newTokenResponse = refreshToken(currentTokenResponse.getRefreshToken());
                        // Cache the new token response
                        wholegoodsCache.cacheIonTokenResponse("ION", newTokenResponse);
                        return getPicklistItems(partsRequest, version);
                    } else {
                        LOG.info("No refresh token available. Getting new token with password grant");
                        wholegoodsCache.evictCachedIonToken("ION");
                        return getPicklistItems(partsRequest, version);
                    }
                } catch (Exception refreshException) {
                    LOG.warn("Refresh token failed, falling back to password grant: {}", refreshException.getMessage());
                    wholegoodsCache.evictCachedIonToken("ION");
                    return getPicklistItems(partsRequest, version);
                }
            } else {
                String mesg = e.getMessage();
                LOG.error("ION Picklist Error Code : {}, error message", e.getStatusCode(), mesg);
                throw new ServiceException(
                        new ErrorMessage(500, "ION", getFormattedServiceName("ION_GET_PICKLIST_SERVICE"), mesg,
                                "ION Service failed to process the request. "+ mesg, null));
            }
        } catch (Exception exception) {
            String mesg = exception.getMessage();
            LOG.error("ION Error : {}", exception);
            throw new ServiceException(
                    new ErrorMessage(500, "ION", getFormattedServiceName("ION_GET_PICKLIST_SERVICE"), mesg,
                            "Service failed to process the request", null));
        }

        return pickListResponse;
    }

    public PickListDbResponseDTO getPicklistItemsFromDb(PickListDbRequestDTO partsRequest) {
        PickListDbResponseDTO pickListResponse = null;
        ResponseEntity<PickListDbResponseDTO> response = null;
        try {
            LOG.info("Invoke ION to get parts from DB for serial number: {}", partsRequest.getSerialNumber());
            //String url = ionHost + ":" + ionPort + "CustomerApi/IBMSP/partList/sql";
            String url = ionHost + ":" + ionPort + "/infor/CustomerApi/IBMSP/partList/sql";
            LOG.info("Invoke ION URL for picklist v3 : {}", url);
            HttpHeaders headers = new HttpHeaders();
            IonTokenResponse tokenResponse = wholegoodsCache.getIonTokenResponse("ION");
            headers.add("Authorization", "Bearer " + tokenResponse.getAccessToken());

            response = webClient.put().uri(url).body(Mono.just(partsRequest), IonPicklistRequestDTO.class)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(PickListDbResponseDTO.class).block();
            pickListResponse = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("ION Token Expired. Attempting to refresh token");
                try {
                    // Try to refresh using refresh token
                    IonTokenResponse currentTokenResponse = wholegoodsCache.getIonTokenResponse("ION");
                    if (currentTokenResponse != null && StringUtils.isNotBlank(currentTokenResponse.getRefreshToken())) {
                        LOG.info("Using refresh token to get new access token");
                        IonTokenResponse newTokenResponse = refreshToken(currentTokenResponse.getRefreshToken());
                        // Cache the new token response
                        wholegoodsCache.cacheIonTokenResponse("ION", newTokenResponse);
                        return getPicklistItemsFromDb(partsRequest);
                    } else {
                        LOG.info("No refresh token available. Getting new token with password grant");
                        wholegoodsCache.evictCachedIonToken("ION");
                        return getPicklistItemsFromDb(partsRequest);
                    }
                } catch (Exception refreshException) {
                    LOG.warn("Refresh token failed, falling back to password grant: {}", refreshException.getMessage());
                    wholegoodsCache.evictCachedIonToken("ION");
                    return getPicklistItemsFromDb(partsRequest);
                }
            } else {
                String mesg = e.getMessage();
                LOG.error("ION Picklist Error Code : {}, error message", e.getStatusCode(), mesg);
                throw new ServiceException(
                        new ErrorMessage(500, "ION", getFormattedServiceName("ION_GET_PICKLIST_SERVICE_V3"), mesg,
                                "ION Service failed to process the request. "+ mesg, null));
            }
        } catch (Exception exception) {
            String mesg = exception.getMessage();
            LOG.error("ION Error : {}", exception);
            throw new ServiceException(
                    new ErrorMessage(500, "ION", getFormattedServiceName("ION_GET_PICKLIST_SERVICE_V3"), mesg,
                            "Service failed to process the request", null));
        }

        return pickListResponse;
    }

    public String registerProduct(IonProductRegistrationDTO productRegistraionRequest) {
        String productRegistrationResponse = null;
        ResponseEntity<String> response = null;
        try {
            LOG.info("Invoke ION for product registration for Machine Serial number: {}", productRegistraionRequest.getSystemLink().getSerialNumber());
            String url = ionHost + ":" + ionPort + "/infor/CustomerApi/systemlink/aftermarketProductRegistration/SystemLinkServlet";
            LOG.info("Invoke ION URL for product registration : {}", url);
            HttpHeaders headers = new HttpHeaders();
            IonTokenResponse tokenResponse = wholegoodsCache.getIonTokenResponse("ION");
            headers.add("Authorization", "Bearer " + tokenResponse.getAccessToken());

            response = webClient.post().uri(url).body(Mono.just(productRegistraionRequest), IonProductRegistrationDTO.class)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(String.class).block();
            productRegistrationResponse = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("ION Token Expired. Attempting to refresh token");
                try {
                    // Try to refresh using refresh token
                    IonTokenResponse currentTokenResponse = wholegoodsCache.getIonTokenResponse("ION");
                    if (currentTokenResponse != null && StringUtils.isNotBlank(currentTokenResponse.getRefreshToken())) {
                        LOG.info("Using refresh token to get new access token");
                        IonTokenResponse newTokenResponse = refreshToken(currentTokenResponse.getRefreshToken());
                        // Cache the new token response
                        wholegoodsCache.cacheIonTokenResponse("ION", newTokenResponse);
                        return registerProduct(productRegistraionRequest);
                    } else {
                        LOG.info("No refresh token available. Getting new token with password grant");
                        wholegoodsCache.evictCachedIonToken("ION");
                        return registerProduct(productRegistraionRequest);
                    }
                } catch (Exception refreshException) {
                    LOG.warn("Refresh token failed, falling back to password grant: {}", refreshException.getMessage());
                    wholegoodsCache.evictCachedIonToken("ION");
                    return registerProduct(productRegistraionRequest);
                }
            } else {
                String mesg = e.getMessage();
                LOG.error("ION product registration Error Code : {}, error message", e.getStatusCode(), mesg);
                throw new ServiceException(
                        new ErrorMessage(500, "ION", getFormattedServiceName("ION_PRODUCT_REGISTRATION_SERVICE"), mesg,
                                "ION Service failed to process the request. "+ mesg, null));
            }
        } catch (Exception exception) {
            String mesg = exception.getMessage();
            LOG.error("ION Error : {}", exception);
            throw new ServiceException(
                    new ErrorMessage(500, "ION", getFormattedServiceName("ION_PRODUCT_REGISTRATION_SERVICE"), mesg,
                            "Service failed to process the request", null));
        }

        return productRegistrationResponse;
    }

    protected String getFormattedServiceName(String service) {
        return StringUtils.rightPad(service, 30);
    }
}
