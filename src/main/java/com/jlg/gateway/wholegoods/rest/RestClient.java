package com.jlg.gateway.wholegoods.rest;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.net.ssl.SSLContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

@Service
public class RestClient extends RestTemplate{
	
	private static Logger LOG = LoggerFactory.getLogger(RestClient.class);
	
	@Autowired RestClientLoggingInterceptor loggingInterceptor;
	@Autowired ProsRestClienttErrorHandler prosErrorHandler;
	@Autowired BoomiRestClientErrorHandler boomiRestErrorHandler;
	
	@Value("${webservice.connection.timeout}")
	private String connectionTimeout;
	@Value("${webservice.read.timeout}")
	private String connectionReadTimeout;
	@Value("#{'${proxy.url:}'}")
	private String proxyUrl;
	@Value("#{'${proxy.port:8080}'}")
	private String proxyPort;
	@Value("#{'${proxy.enable:false}'}")
	private String proxyEnable;
	
	public RestTemplate createRestTemplate(){
		RestTemplate restTemplate = new RestTemplate();
		try{
			SSLContext context = SSLContext.getInstance("TLSv1.2");
			context.init(null, null, null);


			SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
			factory.setConnectTimeout(Integer.parseInt(connectionTimeout));
			factory.setReadTimeout(Integer.parseInt(connectionReadTimeout));
			
			List<ClientHttpRequestInterceptor> interceptors = new ArrayList<ClientHttpRequestInterceptor>();
			interceptors.add(loggingInterceptor);
			
			restTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(factory));
			restTemplate.setInterceptors(interceptors);
			restTemplate.getMessageConverters().add(0, getjacksonConverter());
			
			return restTemplate;
		}
		catch (Exception e){
			e.printStackTrace();
		}
		return restTemplate;
	}
	
	public RestTemplate createProsRestTemplate(){
		RestTemplate prosRestTemplate = createRestTemplate();
		prosRestTemplate.setErrorHandler(prosErrorHandler);
		
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Integer.parseInt(connectionTimeout));
		factory.setReadTimeout(Integer.parseInt(connectionReadTimeout));

		addProxySettings(factory);
		
		List<ClientHttpRequestInterceptor> interceptors = new ArrayList<ClientHttpRequestInterceptor>();
		interceptors.add(loggingInterceptor);
		
		prosRestTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(factory));
		prosRestTemplate.setInterceptors(interceptors);
		
		return prosRestTemplate;
	}
	
	public RestTemplate createBoomiRestTemplate(){
		RestTemplate boomiRestTemplate = createRestTemplate();
		boomiRestTemplate.setErrorHandler(prosErrorHandler);
		
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Integer.parseInt(connectionTimeout));
		factory.setReadTimeout(Integer.parseInt(connectionReadTimeout));

		addProxySettings(factory);
		
		List<ClientHttpRequestInterceptor> interceptors = new ArrayList<ClientHttpRequestInterceptor>();
		interceptors.add(loggingInterceptor);
		
		boomiRestTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(factory));
		boomiRestTemplate.setInterceptors(interceptors);
		
		return boomiRestTemplate;
	}
	
	public RestTemplate createDamRestTemplate() {
	    RestTemplate restTemplate = new RestTemplate();
	    MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
	    converter.setSupportedMediaTypes(Collections.singletonList(MediaType.TEXT_HTML));
	    restTemplate.getMessageConverters().add(converter);
	    return restTemplate;
	}
	
	private MappingJackson2HttpMessageConverter getjacksonConverter(){
		ObjectMapper mapper = new ObjectMapper();
        MappingJackson2HttpMessageConverter convertor = new MappingJackson2HttpMessageConverter();
        convertor.setObjectMapper(mapper);
        convertor.setSupportedMediaTypes(Collections.singletonList(MediaType.ALL));  
        mapper.enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY);
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        return convertor;
	}

	/**
	 * Add proxy for development on VDI. Dev, Test and Prod has proxy bypass set up.
	 */
	private void addProxySettings(SimpleClientHttpRequestFactory factory) {
		
		if(proxyEnable != null && proxyEnable.equals("true")){
			LOG.info("Adding proxy settings " + proxyUrl);
			
			InetSocketAddress address = new InetSocketAddress(proxyUrl, Integer.parseInt(proxyPort));
			Proxy proxy = new Proxy(Proxy.Type.HTTP, address);
			factory.setProxy(proxy);
		}
	}
	
}
