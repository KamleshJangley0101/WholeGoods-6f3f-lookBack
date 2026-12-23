package com.jlg.gateway.wholegoods.service.clients;

import com.jlg.gateway.wholegoods.dto.atg.AtgFaultCodesRequestDTO;
import com.jlg.gateway.wholegoods.dto.atg.AtgKnowledgeArticleResponseDTO;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.net.ssl.SSLException;
import java.util.Objects;

@Service
public class AtgClient {

    private static final Logger LOG = LoggerFactory.getLogger(AtgClient.class);
    private static final String ATG_CLIENT_SERVICE = "ATG_CLIENT_SERVICE";

    private final WebClient webClient;

    @Value("${atg.host}")
    private String atgHost;

    @Value("${atg.user}")
    private String atgUser;

    @Value("${atg.password}")
    private String atgPassword;

    @Value("${atg.service.knowledgeArticlesForFaultCodes}")
    private String knowledgeArticlesForFaultCodesUrl;

    @Autowired
    public AtgClient(WebClientFactory webClientFactory) throws SSLException {
        this.webClient = webClientFactory.createAtgWebClient();
    }

    public AtgKnowledgeArticleResponseDTO getKnowledgeArticlesForFaultCodes(AtgFaultCodesRequestDTO request) {
        LOG.info("Invoking ATG to get knowledge articles for fault codes");
        MultiValueMap<String, String> headers = buildAuthHeaders();
        AtgKnowledgeArticleResponseDTO responseDTO = null;
        try {
            String url = atgHost + knowledgeArticlesForFaultCodesUrl;
            ResponseEntity<AtgKnowledgeArticleResponseDTO> response = webClient.post()
                    .uri(url)
                    .headers(h -> h.addAll(headers))
                    .body(Mono.just(request), AtgFaultCodesRequestDTO.class)
                    .retrieve()
                    .toEntity(AtgKnowledgeArticleResponseDTO.class)
                    .block();
            responseDTO = Objects.requireNonNull(response).getBody();

        } catch (Exception e) {
            String mesg = e.getMessage();
            LOG.error("ATG getKnowledgeArticlesForFaultCodes error: {}", mesg);
            throw new ServiceException(
                    new ErrorMessage(500, "ATG", getFormattedServiceName(ATG_CLIENT_SERVICE), mesg,
                            "Service failed to process the request", null));
        }
        return responseDTO;
    }

    private MultiValueMap<String, String> buildAuthHeaders() {
        String authToken = Base64.encodeBase64String((atgUser + ":" + atgPassword).getBytes());
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Basic " + authToken);
        headers.add("User-Agent", "Wholegoods Service");
        return headers;
    }

    protected String getFormattedServiceName(String service) {
        return org.apache.commons.lang3.StringUtils.rightPad(service, 30);
    }
}
