package com.jlg.gateway.wholegoods.service;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import com.jlg.gateway.wholegoods.vo.HealthCheckResponseVO;

import javax.net.ssl.SSLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class HealthCheckService {

    final WebClient boomiWebClient;

    @Value("${boomi.heartbeat.url}")
    private String heartbeatUrl;

    @Autowired
    public HealthCheckService(WebClientFactory webClientFactory) throws SSLException {
        super();
        this.boomiWebClient = webClientFactory.createBoomiWebClient();
    }

    /**
     * Get health status for downstream services (Boomi)
     *
     * @return List of HealthCheckResponseVO with health status for each service
     */
    public List<HealthCheckResponseVO> checkAllHealthEndpoints() {
        List<HealthCheckResponseVO> responseList = new ArrayList<>();
        responseList.add(checkBoomiHealth());
        return responseList;
    }

    private HealthCheckResponseVO checkBoomiHealth() {
        HealthCheckResponseVO healthCheckResponse = new HealthCheckResponseVO();
        healthCheckResponse.setService("Boomi");

        try {
            ResponseEntity<Void> response = boomiWebClient.get()
                    .uri(heartbeatUrl)
                    .retrieve()
                    .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
                    .toBodilessEntity()
                    .block();

            healthCheckResponse.setAvailable(response.getStatusCode() == HttpStatus.OK ? "true" : "false");
        } catch (Exception e) {
            healthCheckResponse.setAvailable("false");
        }
        return healthCheckResponse;
    }
}
