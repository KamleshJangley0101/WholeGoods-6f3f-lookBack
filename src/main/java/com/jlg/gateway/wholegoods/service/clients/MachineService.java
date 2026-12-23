package com.jlg.gateway.wholegoods.service.clients;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import javax.net.ssl.SSLException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.PartsManual;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import jakarta.annotation.PostConstruct;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Service
public class MachineService {

   private static final Logger LOG = LoggerFactory.getLogger(MachineService.class);
   private static WebClient webClient;
   @Value("${gateway.machine.host}")
   private String gatewayMachineHost;
   @Value("${gateway.machine.auth}")
   private String machineAuth;
   @Value("${gateway.machine.partsmanual}")
   private String machinePartManualUri;
   @Value("${gateway.machine.jlgmodels}")
   private String machineJLGModelslUri;
   @Value("${webservice.read.timeout}")
   public long serviceTimeout;
   
   public PartsManual getManualNumberbySerialNumber(String serialNumber) {   
       LOG.info("Start - getManualNumberbySerialNumber.");
       String responseJson = "";
       
	   try {
           LOG.info("Request: "+gatewayMachineHost + machinePartManualUri +"?serialNumber=" + serialNumber);
           ResponseEntity<String> response = webClient.get()        		  
        		   .uri(machinePartManualUri +"?serialNumber=" + serialNumber)
                   .retrieve()
                   .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
                   .toEntity(String.class)
                   .timeout(Duration.ofSeconds(serviceTimeout))
                   .block();
           LOG.info("Response: " + response.getBody());
           responseJson = Objects.requireNonNull(response).getBody();
           // Never deserialize an error payload as a success payload.
           if (!response.getStatusCode().is2xxSuccessful()) {
               throw new ServiceException(new ErrorMessage(response.getStatusCode().value(),
                       WholeGoodsConstants.APP_NAME, WholeGoodsConstants.MACHINE_SERVICE,
                       "Get Part Manual by serial number returned " + response.getStatusCode(),
                       "Get Part Manual by serial number returned " + response.getStatusCode(), null));
           }
           ObjectMapper objectMapper = new ObjectMapper();  
           PartsManual partManual = objectMapper.readValue(responseJson, PartsManual.class);
           return partManual;
       } catch (Exception e) {
           LOG.error("Service Error throw exception: "+ e.getMessage()+". "+e.toString());
           LOG.info("Attempting again...");
           try 
           {
        	   LOG.info("Request: "+gatewayMachineHost + machinePartManualUri +"?serialNumber=" + serialNumber);
               ResponseEntity<String> response = webClient.get()        		  
            		   .uri(machinePartManualUri +"?serialNumber=" + serialNumber)
                       .retrieve()
                       .onStatus(status -> status != HttpStatus.OK, clientResponse -> {
                           String errorMessage = "Get Part Manual by serial number failed with exception";
                           return Mono.error(new ServiceException(
                                   new ErrorMessage(500, WholeGoodsConstants.APP_NAME, WholeGoodsConstants.MACHINE_SERVICE,
                                           errorMessage, errorMessage, null)));
                           		//Mono.empty()
                           })                     
                       .toEntity(String.class)
                       .timeout(Duration.ofSeconds(serviceTimeout)).block();
               LOG.info("Response: " + response.getBody());
               responseJson = Objects.requireNonNull(response).getBody();
               if (!response.getStatusCode().is2xxSuccessful()) {
                   throw new ServiceException(new ErrorMessage(response.getStatusCode().value(),
                           WholeGoodsConstants.APP_NAME, WholeGoodsConstants.MACHINE_SERVICE,
                           "Get Part Manual by serial number returned " + response.getStatusCode(),
                           "Get Part Manual by serial number returned " + response.getStatusCode(), null));
               }
               ObjectMapper objectMapper = new ObjectMapper();  
               PartsManual partManual = objectMapper.readValue(responseJson, PartsManual.class);
               return partManual;
           } catch (Exception ex)
           {
        	   ex.printStackTrace();
        	   LOG.error("Service Error throw exception again: "+ ex.getMessage()+". "+ex.toString());
               LOG.error("No exception will be thrown, returning emptry string.");
               return new PartsManual();
           } 
       }       
   }
   
   /**
    * Method added to integrate with the Model table in the AcccesDB database via Machine service.
    * 
    * @return
    */
   public Map<String, String> getJLGModelsMap() {   
       LOG.info("Start - getJLGModelsMap");
       String responseJson = "";
	   try {
           LOG.info("Request: "+"http://"+gatewayMachineHost + machineJLGModelslUri);
           ResponseEntity<String> response = webClient.get()        		  
        		   .uri(machineJLGModelslUri)
                   .retrieve()
                   .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
                   .toEntity(String.class)
                   .timeout(Duration.ofSeconds(serviceTimeout))
                   .block();
           LOG.info("Response: " + response.getBody());
           responseJson = Objects.requireNonNull(response).getBody();
           // Never deserialize an error payload as a success payload.
           if (!response.getStatusCode().is2xxSuccessful()) {
               throw new ServiceException(new ErrorMessage(response.getStatusCode().value(),
                       WholeGoodsConstants.APP_NAME, WholeGoodsConstants.MACHINE_SERVICE,
                       "Get JLG models returned " + response.getStatusCode(),
                       "Get JLG models returned " + response.getStatusCode(), null));
           }
           ObjectMapper objectMapper = new ObjectMapper();  
           Map<String, String> jlgModelsMap = objectMapper.readValue(responseJson, new TypeReference<Map<String, String>>() {});
           return jlgModelsMap;
       } catch (Exception e) {
           LOG.error("Service Error throw exception: "+ e.getMessage()+". "+e.toString());
           LOG.info("Attempting again...");
           try 
           {
        	   LOG.info("Request: "+"http://"+gatewayMachineHost + machineJLGModelslUri);
               ResponseEntity<String> response = webClient.get()        		  
            		   .uri(machineJLGModelslUri)
                       .retrieve()
                       .onStatus(status -> status != HttpStatus.OK, clientResponse -> Mono.empty())
                       .toEntity(String.class)
                       .timeout(Duration.ofSeconds(serviceTimeout))
                       .block();
               LOG.info("Response: " + response.getBody());
               responseJson = Objects.requireNonNull(response).getBody();
               if (!response.getStatusCode().is2xxSuccessful()) {
                   throw new ServiceException(new ErrorMessage(response.getStatusCode().value(),
                           WholeGoodsConstants.APP_NAME, WholeGoodsConstants.MACHINE_SERVICE,
                           "Get JLG models returned " + response.getStatusCode(),
                           "Get JLG models returned " + response.getStatusCode(), null));
               }
               ObjectMapper objectMapper = new ObjectMapper();  
               Map<String, String> jlgModelsMap = objectMapper.readValue(responseJson, new TypeReference<Map<String, String>>() {});
               return jlgModelsMap;
           } catch (Exception ex)
           {
        	   ex.printStackTrace();
        	   LOG.error("Service Error throw exception again: "+ ex.getMessage()+". "+ex.toString());
               LOG.error("No exception will be thrown, returning emptry string.");
               return new HashMap<String, String>();
           } 
       }       
   }
   
   @PostConstruct
   private void getWebClient() throws SSLException {
       LOG.info("Creating WebClient");
       SslContext context = SslContextBuilder.forClient().trustManager(InsecureTrustManagerFactory.INSTANCE).build();

       ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
               .evictInBackground(Duration.ofSeconds(300)).build();

       HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));

       webClient = WebClient.builder().baseUrl(gatewayMachineHost)
               .defaultHeader("Authorization", "Basic " + machineAuth)
               .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
               .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
               .clientConnector(new ReactorClientHttpConnector(httpClient)).build();
   }
}
