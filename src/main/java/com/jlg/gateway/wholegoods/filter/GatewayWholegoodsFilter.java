package com.jlg.gateway.wholegoods.filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import com.jlg.gateway.wholegoods.util.LogSanitizer;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GatewayWholegoodsFilter implements Filter{

	private static final Logger LOG = LoggerFactory.getLogger(GatewayWholegoodsFilter.class);
	private static final String TRACE_ID_KEY = "jlg-trace-id";
	
	@Override
	public void destroy() {
		
	}
	
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		try{
			String traceId = null;
			if (request instanceof HttpServletRequest httpRequest) {
				traceId = httpRequest.getHeader(TRACE_ID_KEY);
			}
			if (traceId == null || traceId.isBlank()) {
				traceId = UUID.randomUUID().toString();
			} else {
				traceId = LogSanitizer.sanitize(traceId.trim());
			}
			String mdcData = String.format("[%s:%s] ", TRACE_ID_KEY, traceId);
			MDC.put("mdcData", mdcData); //Mapped Diagnostic Context (MDC)
	        ContentCachingRequestWrapper cachedRequest = null;
	        if (request instanceof HttpServletRequest) {
				// wrapper allows retrieval of request body in an ExceptionHandler
	        	cachedRequest = new ContentCachingRequestWrapper((jakarta.servlet.http.HttpServletRequest) request);
			}
	        MDC.put(TRACE_ID_KEY, traceId);
			if (response instanceof HttpServletResponse httpResponse) {
				httpResponse.setHeader(TRACE_ID_KEY, traceId);
			}
			chain.doFilter(request, response);
			
		}
		finally{
			// Tear down MDC data. Cleans up the ThreadLocal data
	        MDC.clear();
		}
	}

	@Override
	public void init(FilterConfig arg0) throws ServletException {
		
	}
}
