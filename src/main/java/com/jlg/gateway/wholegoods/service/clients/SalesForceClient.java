package com.jlg.gateway.wholegoods.service.clients;

import java.util.Objects;
import java.util.Optional;

import javax.net.ssl.SSLException;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.jlg.gateway.wholegoods.configuration.WholegoodsCache;
import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorRequestDTO;
import com.jlg.gateway.wholegoods.dto.dealerlocator.DealerLocatorResponseDTO;
import com.jlg.gateway.wholegoods.dto.knowledgeArticle.KnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;

import reactor.core.publisher.Mono;

@Service
public class SalesForceClient {
    private static final Logger LOG = LoggerFactory.getLogger(SalesForceClient.class);
    private final WebClient webClient;

    @Value("${salesforce.host}")
    private String SALESFORCE_HOST;

    @Value("${salesforce.getAccessToken.url}")
    private String ACCESS_TOKEN_URL;

    @Value("${salesforce.dealerlocator.endpoint}")
    private String DEALER_LOCATOR_ENDPOINT_URL;
    
    @Value("${salesforce.agdealerlocator.endpoint}")
    private String AG_DEALER_LOCATOR_ENDPOINT_URL;
    
    @Value("${salesforce.getAccessToken.grantType}")
    private String ACCESS_GRANT_TYPE;

    @Value("${salesforce.getAccessToken.clientId}")
    private String ACCESS_CLIENT_ID;

    @Value("${salesforce.getAccessToken.clientSecret}")
    private String ACCESS_CLIENT_SECRET;

    @Value("${salesforce.getAccessToken.user}")
    private String ACCESS_USER;

    @Value("${salesforce.getAccessToken.password}")
    private String ACCESS_PASSWORD;

    @Autowired
    private WholegoodsCache wholegoodsCache;

    @Autowired
    public SalesForceClient(WebClientFactory webClientFactory) throws SSLException {
        this.webClient = webClientFactory.createSalesforceWebClient();
    }

    public String getToken() {
        LOG.info("invoking SalesForce OAuth token endpoint");
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        AccessToken accessTokenResponse = null;
        ResponseEntity<AccessToken> response = null;
        try {
            String tokenUrl = SALESFORCE_HOST + ACCESS_TOKEN_URL + "?grant_type=" + ACCESS_GRANT_TYPE + "&client_id=" + ACCESS_CLIENT_ID + "&client_secret=" + ACCESS_CLIENT_SECRET + "&username=" + ACCESS_USER + "&password=" + ACCESS_PASSWORD;

            response = webClient.post().uri(tokenUrl).headers(h -> h.addAll(headers)).retrieve()
                    .toEntity(AccessToken.class).block();
            accessTokenResponse = Objects.requireNonNull(response).getBody();
        } catch (Exception e) {
            String mesg = e.getMessage();
            LOG.error("SalesForce token retrieval Error : {}", mesg);
            throw new ServiceException(
                    new ErrorMessage(500, "SalesForce", getFormattedServiceName("SALESFORCE_TOKEN_SERVICE"), mesg,
                            "Service failed to process the token request", null));
        }
        return Objects.requireNonNull(accessTokenResponse).getAccessToken();
    }

    public MultiValueMap<String, String> getRequestHeader() {
        String token = wholegoodsCache.getSFToken("SF");
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Bearer " + token);
        return headers;
    }

    public DealerLocatorResponseDTO[] getDealerLocations(DealerLocatorRequestDTO request) {
        LOG.info("invoking Salesforce Dealer locator endpoint");
        var headers = getRequestHeader();
        DealerLocatorResponseDTO[] dealerLocations = null;
        ResponseEntity<DealerLocatorResponseDTO[]> response = null;
        try {
            String dealerLocatorUrl = SALESFORCE_HOST + DEALER_LOCATOR_ENDPOINT_URL;

            response = webClient.post().uri(dealerLocatorUrl).body(Mono.just(request), DealerLocatorRequestDTO.class)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(DealerLocatorResponseDTO[].class).block();
            dealerLocations = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("SF Token Expired. get new token and try again");
                wholegoodsCache.evictCachedToken("SF");
                wholegoodsCache.getSFToken("SF");
                getDealerLocations(request);
            } else {
                String mesg = e.getMessage();
                LOG.error("SalesForce Get Dealer locators Error : {}", mesg);
                throw new BadRequestException(
                        new ErrorMessage(400, "SalesForce", getFormattedServiceName("SALESFORCE_GET_TOKEN_SERVICE"),
                                mesg, "Service failed to process the request", null));
            }
        } catch (Exception e) {
            String mesg = e.getMessage();
            LOG.error("SalesForce Error : {}", mesg);
            throw new ServiceException(
                    new ErrorMessage(500, "SalesForce", getFormattedServiceName("SALESFORCE_DEALER_LOCATOR_SERVICE"), mesg,
                            "Service failed to process the request", null));
        }

        return dealerLocations;
    }
    
    public DealerLocatorResponseDTO[] getAGDealerLocations(DealerLocatorRequestDTO request) {
        LOG.info("invoking Salesforce AG Dealer locator endpoint");
        var headers = getRequestHeader();
        DealerLocatorResponseDTO[] dealerLocations = null;
        ResponseEntity<DealerLocatorResponseDTO[]> response = null;
        try {
            String agDealerLocatorUrl = SALESFORCE_HOST + AG_DEALER_LOCATOR_ENDPOINT_URL;

            response = webClient.post().uri(agDealerLocatorUrl).body(Mono.just(request), DealerLocatorRequestDTO.class)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(DealerLocatorResponseDTO[].class).block();
            dealerLocations = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("SF Token Expired. get new token and try again");
                wholegoodsCache.evictCachedToken("SF");
                wholegoodsCache.getSFToken("SF");
                getDealerLocations(request);
            } else {
                String mesg = e.getMessage();
                LOG.error("SalesForce Get Dealer locators Error : {}", mesg);
                throw new BadRequestException(
                        new ErrorMessage(400, "SalesForce", getFormattedServiceName("SALESFORCE_GET_TOKEN_SERVICE"),
                                mesg, "Service failed to process the request", null));
            }
        } catch (Exception e) {
            String mesg = e.getMessage();
            LOG.error("SalesForce Error : {}", mesg);
            throw new ServiceException(
                    new ErrorMessage(500, "SalesForce", getFormattedServiceName("SALESFORCE_DEALER_LOCATOR_SERVICE"), mesg,
                            "Service failed to process the request", null));
        }

        return dealerLocations;
    }

    public KnowledgeArticleResponseDTO getKnowledgeArticles(Optional queryId) {
        LOG.info("invoking Salesforce to fetch knowledge articles");
        var headers = getRequestHeader();
        ResponseEntity<KnowledgeArticleResponseDTO> response = null;
        KnowledgeArticleResponseDTO responseJson = null;
        try {
            String queryParams = "?q=SELECT Id,KnowledgeArticleId,PublishStatus,Language,CreatedDate,Title,Summary,ArticleNumber,SourceId,RecordTypeId,AssignmentDate,AssignmentDueDate,Machine_Fault_Code_Description__c,Machine_Fault_Code__c,Possible_Causes__c, Problem_Description__c,Tools_Needed_for_Resolution__c,Beginning_Serial_Number__c,Ending_Serial_Number__c,Engine_Fault_Code_Description__c,Engine_Fault_Code__c,Fault_Code_Engine_Type__c,Symptoms__c,Model_s__c,Section__c,Product_Type__c,Useful_Documents__c,Troubleshooting_Guide__c,Notes__c,LastModifiedDate,IsVisibleInCsp FROM Knowledge__kav where PublishStatus='Online' and Language='en_US'";
            String kaUrl = SALESFORCE_HOST + "/data/v53.0/query/" + queryId.orElse("") +  queryParams;
            response = webClient.get().uri(kaUrl)
                    .headers(h -> h.addAll(headers)).retrieve().toEntity(KnowledgeArticleResponseDTO.class).block();
            responseJson  = Objects.requireNonNull(response).getBody();
        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.UNAUTHORIZED)) {
                LOG.info("SF Token Expired. get new token and try again");
                wholegoodsCache.evictCachedToken("SF");
                wholegoodsCache.getSFToken("SF");
                getKnowledgeArticles(queryId);
            } else {
                String mesg = e.getMessage();
                LOG.error("SalesForce Fetch Knowledge Articles Error : {}", mesg);
                throw new BadRequestException(
                        new ErrorMessage(400, "SalesForce", getFormattedServiceName("SALESFORCE_GET_KNOWELDGE_ARTICLES_SERVICE"),
                                "Service failed to process the request", mesg , null));
            }
        } catch (Exception e) {
            String mesg = e.getMessage();
            LOG.error("SalesForce KA Error : {}", mesg);
            throw new ServiceException(
                    new ErrorMessage(500, "SalesForce", getFormattedServiceName("SALESFORCE_GET_KNOWELDGE_ARTICLES_SERVICE"), mesg,
                            "Service failed to process the request", null));
        }

        return responseJson;
    }

    protected String getFormattedServiceName(String service) {
        return StringUtils.rightPad(service, 30);
    }

}
