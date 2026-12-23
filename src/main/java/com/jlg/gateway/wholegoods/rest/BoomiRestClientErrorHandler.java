package com.jlg.gateway.wholegoods.rest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResponseErrorHandler;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorCode;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.NoDataFoundException;
import com.jlg.gateway.wholegoods.exception.ServiceException;

@Component
public class BoomiRestClientErrorHandler implements ResponseErrorHandler {
	private static final Logger log = LoggerFactory.getLogger(ProsRestClienttErrorHandler.class);
    private static final ObjectWriter ow = new ObjectMapper().writer();
    
    private MappingJackson2HttpMessageConverter jsonConverter = new MappingJackson2HttpMessageConverter();
   
	@Override
	public void handleError(ClientHttpResponse response) throws IOException {
		
		switch (response.getStatusCode().value()) {
		case 400:
		{
			log.error("Processing bad Rerquest  -> 400 BAD REQUEST ERROR");
    		jsonConverter.getObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    		ProsClientError errorResponse = (ProsClientError)jsonConverter.read(ProsClientError.class, response);
			List<ErrorCode> errors = new ArrayList<ErrorCode>();
			
			String eMessage = errorResponse.getMessage() ;
			String developerMessage = String.format("BadRequestException. %s", eMessage);
			
			log.error("PROS Service returned error: {} {}. Error Response -->  \n{} ", response.getStatusCode(), response.getStatusText(), ow.writeValueAsString(errorResponse));
			ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), "SERVICE", null, eMessage, developerMessage, errors);
			throw new BadRequestException(em);
			
		}
		case 401:
		{
			log.error("401 UN-AUTHORIZED ERROR");
		}
		case 403:
		{
			log.error("403 FORBIDDEN ERROR");			
		}	
		case 500:
		{
			log.error("500 INTERNAL SERVER ERROR");
			jsonConverter.getObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
			List<ErrorCode> errors = new ArrayList<ErrorCode>();
			String eMessage = "REQUEST FAILED TO PROCESS . 500 INTERNAL SERVER ERROR.";
			String developerMessage = String.format("ServiceException. 500 INTERNAL SERVER ERROR.");
			ErrorMessage em = new ErrorMessage(HttpStatus.INTERNAL_SERVER_ERROR.value(), "PROS", null, eMessage, developerMessage, errors);
			throw new ServiceException(em);
		}
		case 404:
		{
			log.error("404 NOT_FOUND ERROR");			
		}
		default:
			return;
		}
	}

	@Override
	public boolean hasError(ClientHttpResponse response) throws IOException {
		switch (response.getStatusCode().value()) {
		case 401:
			return true;
		case 400:
			return true;
		case 403:
			return true;	
		case 500:
			return true;
		case 404:
			return true;	
		case 200:
			return false;
		default:
			return false;
		}
	}
}
