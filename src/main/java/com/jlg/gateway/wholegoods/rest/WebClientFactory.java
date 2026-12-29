package com.jlg.gateway.wholegoods.rest;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import javax.net.ssl.SSLException;

import org.eclipse.jetty.client.dynamic.HttpClientTransportDynamic;
import org.eclipse.jetty.client.http.HttpClientConnectionFactory;
import org.eclipse.jetty.io.ClientConnectionFactory;
import org.eclipse.jetty.io.ClientConnector;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.JettyClientHttpConnector;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;

@Service
public class WebClientFactory {

    private static final Logger LOG = LoggerFactory.getLogger(RestClient.class);
    private static final String TRACE_ID_KEY = "jlg-trace-id";

    @Value("${webservice.connection.timeout}")
    private String connectionTimeout;
    @Value("${webservice.read.timeout}")
    private String connectionReadTimeout;

    @Value("${boomi.host}")
    private String boomiHost;
    @Value("${pros.host}")
    private String prosHost;
    @Value("${dams.host}")
    private String damsHost;
    @Value("${dams.v5.host}")
    private String damsV5Host;
    @Value("${ion.host}")
    private String ionHost;
    @Value("${windchill.host}")
    private String windchillHost;
    @Value("${salesforce.host}")
    private String salesforceHost;
    @Value("${gateway.machine.host}")
    private String gatewayMachineHost;
    @Value("${atg.host}")
    private String atgHost;
    

    private WebClient createWebClient(String baseUrl, ExchangeFilterFunction errorHandler) throws SSLException {
        LOG.info("Creating WebClient");
        
        SslContextFactory.Client sslContextFactory = new SslContextFactory.Client();
        ClientConnector connector = new ClientConnector();
        connector.setConnectTimeout(Duration.ofSeconds(60));
        connector.setIdleTimeout(Duration.ofSeconds(120));
        ClientConnectionFactory.Info http1 = HttpClientConnectionFactory.HTTP11;
        connector.setSslContextFactory(sslContextFactory);

        HttpClientTransportDynamic transport = new HttpClientTransportDynamic(connector, http1);

        org.eclipse.jetty.client.HttpClient httpClient = new org.eclipse.jetty.client.HttpClient(transport) {
            @Override
            public org.eclipse.jetty.client.api.Request newRequest(java.net.URI uri) {
            	org.eclipse.jetty.client.api.Request request = super.newRequest(uri);
                return enhance(request);
            }
        };
        httpClient.getSslContextFactory().setTrustAll(true); 
       
        var webClient = WebClient.builder().baseUrl(baseUrl).clientConnector(new JettyClientHttpConnector(httpClient))
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(64 * 1024 * 1024));

        if (errorHandler != null) {
            webClient.filter(errorHandler);
        }

        return webClient.build();
    }
    
    private WebClient getGenericWebClient() throws SSLException
	{
		LOG.info("Creating WebClient for Boomi");			
		SslContext context = SslContextBuilder.forClient()
			    .trustManager(InsecureTrustManagerFactory.INSTANCE)
			    .build();

		ConnectionProvider provider = ConnectionProvider.builder("timeout").maxIdleTime(Duration.ofSeconds(120))
														.evictInBackground(Duration.ofSeconds(300)).build();

		HttpClient httpClient = HttpClient.create(provider).secure(t -> t.sslContext(context));
		    		
		return WebClient.builder()
				.clientConnector(new ReactorClientHttpConnector(httpClient))
				.codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024)) //16MB
				.build();
	} 

    public WebClient createProsWebClient() throws SSLException {
        return createWebClient(prosHost, WebClientErrorHandler.prosErrorHandler());
    }

    public WebClient createBoomiWebClient() throws SSLException {
        return createWebClient(boomiHost, WebClientErrorHandler.boomiErrorHandler());
    }

    public WebClient createDamWebClient() throws SSLException {
        return createWebClient(damsHost, null);
    }
    
    public WebClient createDamV5WebClient() throws SSLException {
        return createWebClient(damsV5Host, null);
    }

    public WebClient createIonWebClient() throws SSLException {
        return createWebClient(ionHost, null);
    }
    
    public WebClient createWindchillWebClient() throws SSLException {
        return createWebClient(windchillHost, null);
    }
    
    public WebClient createSalesforceWebClient() throws SSLException {
        return createWebClient(salesforceHost, null);
    }
    
    public WebClient createMachineServiceWebClient()throws SSLException {
    	return createWebClient(gatewayMachineHost, null);
    }

    public WebClient createAtgWebClient() throws SSLException {
        return createWebClient(atgHost, null);
    }
    
    public WebClient createGenericWebClient()throws SSLException {
        return getGenericWebClient();
    }
    
    /**
     * Method that adds logging to the incoming request at each interval
     */
    private org.eclipse.jetty.client.api.Request enhance(org.eclipse.jetty.client.api.Request inboundRequest) {
        String traceId = MDC.get(TRACE_ID_KEY);
        StringBuilder logRequest = new StringBuilder();
        StringBuilder logResponse = new StringBuilder();
        // Request Logging
        inboundRequest.onRequestBegin(request -> {
            logRequest.append("External Request ===> : ")
                .append("URI: ")
                .append(request.getURI());
            if (traceId != null) {
                logRequest.append("\t").append(TRACE
                    _ID_KEY).append(": ").append(traceId);
            }
        });
        inboundRequest.onRequestContent((request, content) -> {
        	try {
				logRequest.append("\tRequest Body: ").append(URLDecoder.decode(StandardCharsets.UTF_8.decode(content).toString(), StandardCharsets.UTF_8.name()).replaceAll("\n","").replaceAll("\t",""));
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			}
        });
        
        // Response Logging
        inboundRequest.onResponseBegin(response ->
        	logResponse.append("\tExternal Response ===> : ")
                .append("Status: ")
                .append(response.getStatus()));
        inboundRequest.onResponseContent(((response, content) -> {
            logResponse.append("\tResponse Body: " + StandardCharsets.UTF_8.decode(content).toString().replaceAll("\n","").replaceAll("\t",""));
        }));

        inboundRequest.onResponseSuccess(response -> {
            String previousTraceId = MDC.get(TRACE_ID_KEY);
            if (traceId != null) {
                MDC.put(TRACE_ID_KEY, traceId);
            }
            try {
                LOG.info(logRequest.toString() + logResponse.toString());
            } finally {
                if (previousTraceId != null) {
                    MDC.put(TRACE_ID_KEY, previousTraceId);
                } else {
                    MDC.remove(TRACE_ID_KEY);
                }
            }
        });
        // Return original request
        return inboundRequest;
    }
}
