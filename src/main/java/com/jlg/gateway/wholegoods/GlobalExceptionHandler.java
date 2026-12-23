package com.jlg.gateway.wholegoods;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorCode;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.NoDataFoundException;
import com.jlg.gateway.wholegoods.exception.ServiceException;

import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;

@ControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {
	
	private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);
	private static final Logger LogAnalytics = LoggerFactory.getLogger("analytics");
	
	private static final ObjectWriter ow = new ObjectMapper().writer();
	private static final String DEFAULT_SERVICE = "GATEWAY_SERVICE";
	private static final String E_MESSAGE = null;
	private static final String DEV_MESSAGE = null;
	@Autowired private MessageSource messageSource;
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> bindException(BindException exception, HttpServletRequest request) {
		LOG.error("Processing BindException");
		List<ErrorCode> errors = new ArrayList<ErrorCode>();
		for(ObjectError err : exception.getAllErrors()){
			errors.add(getError(err.getDefaultMessage()));
		}
		String eMessage = "";
		String developerMesage = "";
		ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, eMessage, developerMesage, errors);
		logRequest(request);
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> servletRequestBindingException(ServletRequestBindingException exception, HttpServletRequest request) {
		LOG.error("Processing ServletRequestBindingException");
		ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors(exception.getMessage()));
		logRequest(request);
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> typeMismatchException(TypeMismatchException exception, HttpServletRequest request) {
		LOG.error("Processing TypeMismatchException");
		ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors(exception.getMessage()));
		logRequest(request);
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> httpMessageNotReadableException(HttpMessageNotReadableException exception, HttpServletRequest request) {
		ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors(exception.getMostSpecificCause().getMessage()));
		LOG.error("Processing HttpMessageNotReadableException. {}", exception);
		logRequest(request);
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.BAD_REQUEST);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> methodArgumentNotValidException(MethodArgumentNotValidException exception, HttpServletRequest request) throws JsonProcessingException {
		LOG.error("Processing MethodArgumentNotValidException");
		String serviceName = DEFAULT_SERVICE;
		List<ErrorCode> errors = new ArrayList<ErrorCode>();
		for(ObjectError err : exception.getBindingResult().getAllErrors()){
			if(err instanceof FieldError){
				FieldError ferr = (FieldError) err;
				errors.add(getError(ferr.getField(), ferr.getDefaultMessage()));
				serviceName = ferr.getObjectName();
			}else{
				errors.add(getError(err.getDefaultMessage()));
			}
		}
		String eMessage = String.format("%s failed to process. \n Reason: %s . \n Request: %s", serviceName, exception.getMessage(), getRequestBody(request));
		
		ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME, null, eMessage, "Request Validation Failed", errors);
		logRequest(request);
		logError(em);
		String developerMesage = String.format("%s : Fail   . %s", getFormattedServiceName(serviceName), "Request Validation Failed");
		LogAnalytics.info(developerMesage);
		
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.BAD_REQUEST);
	}
	
	private String getFormattedServiceName(String serviceName){
		return StringUtils.rightPad(serviceName, 30);
	}

	@ExceptionHandler
	public ResponseEntity<ErrorMessage> badRequestException(HttpServletRequest request, BadRequestException exception) {
		LOG.error("Processing BadRequestException");
		LogAnalytics.info(exception.getErrorMessage().getDeveloperMessage());
		logError(exception.getErrorMessage());
		
		return new ResponseEntity<ErrorMessage>(exception.getErrorMessage(), HttpStatus.valueOf(exception.getErrorMessage().getHttpStatus()));
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> noDataFoundException(HttpServletRequest request, NoDataFoundException exception) {
		LOG.error("Processing NoDataFoundException");
		LogAnalytics.info(exception.getErrorMessage().getDeveloperMessage());
		
		exception.getErrorMessage().setHttpStatus(HttpStatus.NOT_FOUND.value());
		logError(exception.getErrorMessage());
		
		return new ResponseEntity<ErrorMessage>(exception.getErrorMessage(), HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> serviceException(HttpServletRequest request, ServiceException exception) {
		LOG.error("Processing ServiceException");
		
		exception.getErrorMessage().setHttpStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
		ErrorCode error = new ErrorCode(null, "Internal Server Error");
		List<ErrorCode> errors = new ArrayList<ErrorCode>();
		errors.add(error);
		exception.getErrorMessage().setErrors(errors);
		logError(exception.getErrorMessage());
		
		return new ResponseEntity<ErrorMessage>(exception.getErrorMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> accessDeniedException(AccessDeniedException exception) {
		LOG.error("Processing AccessDeniedException");
		ErrorMessage em = new ErrorMessage(HttpStatus.FORBIDDEN.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors(exception.getMessage()));
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.FORBIDDEN);
	}
	
	
	@ExceptionHandler
	public ResponseEntity<ErrorMessage> authenticationCredentialsNotFoundException(AuthenticationCredentialsNotFoundException exception) {
		LOG.error("Processing AuthenticationCredentialsNotFoundException");
		ErrorMessage em = new ErrorMessage(HttpStatus.UNAUTHORIZED.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors("Authorization Header not found in the request"));
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		return new ResponseEntity<ErrorMessage>(em, HttpStatus.UNAUTHORIZED);
	}

	@ExceptionHandler
	public ResponseEntity<ErrorMessage> genericException(Exception exception) {
		LOG.error(String.format("Processing %s", exception.getClass()));
		LOG.error("GenericException : ", exception);
		ErrorMessage em = new ErrorMessage(HttpStatus.INTERNAL_SERVER_ERROR.value(), WholeGoodsConstants.APP_NAME, DEFAULT_SERVICE, E_MESSAGE, DEV_MESSAGE, getErrors("Internal Server Error"));
		logError(em);
		LogAnalytics.info(em.getDeveloperMessage());
		return new ResponseEntity<>(em, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private ErrorCode getError(String message){
		ErrorCode errorCode = new ErrorCode(null, getMessage(message));
		return errorCode;
		
	}
	
	private ErrorCode getError(String field, String message){
		ErrorCode errorCode = new ErrorCode(field, getMessage(message));
		return errorCode;
		
	}
	
	private List<ErrorCode> getErrors(String message){
		List<ErrorCode> errors = new ArrayList<ErrorCode>();
		ErrorCode errorCode = new ErrorCode(null, getMessage(message));
		errors.add(errorCode);
		return errors;
		
	}

	private void logRequest(HttpServletRequest request) {
		String url = request.getRequestURI();
		String httpMethod = request.getMethod();
		
		String requestJSON = "original message is not available";
		String reqBody = String.format("Executing Ecommerce Gateway service --> %s : %s, with parameter(s) -->\n", httpMethod, url);
		ServletRequest nestedReq = request;
		while (nestedReq instanceof HttpServletRequestWrapper) {
			if (nestedReq instanceof ContentCachingRequestWrapper) {
				requestJSON = IOUtils.toString(((ContentCachingRequestWrapper)nestedReq).getContentAsByteArray(), nestedReq.getCharacterEncoding());
				reqBody = reqBody + requestJSON;
				break;
			}
			nestedReq = ((HttpServletRequestWrapper)nestedReq).getRequest();
		}
		LOG.info(reqBody);
	}
	
	private String getRequestBody(HttpServletRequest request) {
		
		String requestJSON = "original message is not available";
		ServletRequest nestedReq = request;
		while (nestedReq instanceof HttpServletRequestWrapper) {
			if (nestedReq instanceof ContentCachingRequestWrapper) {
				requestJSON = IOUtils.toString(((ContentCachingRequestWrapper)nestedReq).getContentAsByteArray(), nestedReq.getCharacterEncoding());
				break;
			}
			nestedReq = ((HttpServletRequestWrapper)nestedReq).getRequest();
		}
		return requestJSON;
	}
	
	
	
	private String getMessage(String code){
		if(StringUtils.isBlank(code)) return null;
		String msg = messageSource.getMessage(code, null, code, Locale.getDefault());
		return msg;
	}
	
	private void logError(ErrorMessage errorMessage){
		try {
			LOG.error("Error Message returned from WholeGoods Gateway --> {}", ow.writeValueAsString(errorMessage));
		} catch (JsonProcessingException e) {
			LOG.error("Error parsing errorMessage object");
		}
	}
}
