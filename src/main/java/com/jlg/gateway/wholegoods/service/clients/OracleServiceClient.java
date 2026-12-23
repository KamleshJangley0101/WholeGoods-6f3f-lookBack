package com.jlg.gateway.wholegoods.service.clients;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.PartsManual;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubRequestDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubResponseDTO;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.vo.IonMachineDetailRequestVO;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

import javax.net.ssl.SSLException;
import java.time.Duration;
import java.util.Objects;

@Service
public class OracleServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(OracleServiceClient.class);
    private static WebClient webClient;
    @Value("${ole.host.url}")
    private String oleHost;
    @Value("${ole.user}")
    private String oleUser;
    @Value("${ole.password}")
    private String olePassword;
    @Value("${ole.MACHINE_SYNC_SERVICE.uri}")
    private String machineSyncUri;
    @Value("${webservice.read.timeout}")
    public long serviceTimeout;
    @Value("${ole.TECH_PUBS_SERVICE.uri}")
    private String techPubsUri;

    /** Largest oleapis response body kept in memory: 100 machines can return a large techPubs list. */
    private static final int MAX_IN_MEMORY_BYTES = 50 * 1024 * 1024;

    /**
     * POST /api/v1/machines/techPubs with the default oleapis timeout (webservice.read.timeout, in ms), as used
     * by the tech-manuals search.
     *
     * @see #getTechPubMappings(OleTechPubRequestDTO, long)
     */
    public OleCallResult getTechPubMappings(OleTechPubRequestDTO request) {
        return getTechPubMappings(request, serviceTimeout);
    }

    /**
     * POST /api/v1/machines/techPubs for one batch of machines (bulk-load).
     * Request and response bodies are never logged (they are very large).
     *
     * @return the HTTP status and body of a 2xx response
     * @throws OleCallException for a non-2xx response (with its status) or any other failure such as a
     *         timeout (status 0)
     */
    public OleCallResult getTechPubMappings(OleTechPubRequestDTO request, long timeoutMs) {
        String url = oleHost + techPubsUri;
        try {
            ResponseEntity<OleTechPubResponseDTO> response = webClient.post().uri(url)
                    .body(Mono.just(request), OleTechPubRequestDTO.class)
                    .retrieve().toEntity(OleTechPubResponseDTO.class)
                    .timeout(Duration.ofMillis(timeoutMs)).block();
            if (response == null) {
                throw new OleCallException(0, "oleapis returned no response");
            }
            return new OleCallResult(response.getStatusCode().value(), response.getBody());
        }
        catch (WebClientResponseException e) {
            throw new OleCallException(e.getStatusCode().value(),
                    "oleapis returned HTTP " + e.getStatusCode().value() + " " + e.getStatusText() + " from " + url, e);
        }
        catch (OleCallException e) {
            throw e;
        }
        catch (Exception e) {
            throw new OleCallException(0, "oleapis call to " + url + " failed: " + e.getClass().getSimpleName()
                    + (e.getMessage() != null ? " - " + e.getMessage() : ""), e);
        }
    }

    /** Status code and body of a successful oleapis tech pubs call. */
    public record OleCallResult(int status, OleTechPubResponseDTO body) {
    }

    /** A failed oleapis tech pubs call. status is the HTTP status, or 0 when there was no HTTP response. */
    public static class OleCallException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        private final int status;

        public OleCallException(int status, String message) {
            super(message);
            this.status = status;
        }

        public OleCallException(int status, String message, Throwable cause) {
            super(message, cause);
            this.status = status;
        }

        public int getStatus() {
            return status;
        }
    }

    public void sendMachineDataToOle(IonMachineDetailRequestVO request) {
        LOG.info("Start - sendMachineDataToOle.");
        String url = oleHost + machineSyncUri;
        LOG.info("Request: "+oleHost + machineSyncUri);
        try {
            ResponseEntity<String> response = webClient.post().uri(url).body(Mono.just(request), IonMachineDetailRequestVO.class)
                    .retrieve().toEntity(String.class).timeout(Duration.ofSeconds(serviceTimeout)).block();
            LOG.info("sendMachineDataToOle Response: " + response.getBody());
        }
        catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.BAD_REQUEST)) {
                LOG.info("SF Token Expired. get new token and try again");
                throw new BadRequestException(
                        new ErrorMessage(400, "Oracle", "syncMachineDetails",
                                "syncMachineDetails", "Oracle Service returned 400 error: " + e.getResponseBodyAsString(), null));
            }
            throw new ServiceException(
                    new ErrorMessage(e.getStatusCode().value(), "Oracle", "syncMachineDetails",
                            "syncMachineDetails", "Oracle Service returned error: " + e.getResponseBodyAsString(), null));
        }
        catch (Exception e) {
            LOG.error("Exception occurred while calling Oracle Service: ", e);
            throw new ServiceException(
                    new ErrorMessage(500, "Oracle", "syncMachineDetails",
                            "syncMachineDetails", "Exception occurred while calling Oracle Service: " + e.getMessage(), null));
        }
    }

    public MultiValueMap<String, String> getRequestHeader(){

        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        String authString = oleUser + ":" + olePassword;
        String authToken = Base64.encodeBase64String(authString.getBytes());

        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Basic "+authToken);
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);

        return headers;
    }

    @PostConstruct
    private void getWebClient() throws SSLException {
        LOG.info("Creating WebClient");
        SslContext context = SslContextBuilder.forClient().trustManager(InsecureTrustManagerFactory.INSTANCE).build();

        ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
                .evictInBackground(Duration.ofSeconds(300)).build();

        HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
        String authString = oleUser + ":" + olePassword;
        String authToken = Base64.encodeBase64String(authString.getBytes());
        webClient = WebClient.builder().baseUrl(oleHost)
                .defaultHeader("Authorization", "Basic "+authToken)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(MAX_IN_MEMORY_BYTES))
                .clientConnector(new ReactorClientHttpConnector(httpClient)).build();
    }
}
