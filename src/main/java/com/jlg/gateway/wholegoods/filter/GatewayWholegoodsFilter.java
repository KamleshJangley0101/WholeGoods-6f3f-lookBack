package com.jlg.gateway.wholegoods.filter;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class GatewayWholegoodsFilter implements Filter{

	private static final Logger LOG = LoggerFactory.getLogger(GatewayWholegoodsFilter.class);
	
	@Override
	public void destroy() {
		
	}
	
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		try{
			UUID requestId = UUID.randomUUID();
			String mdcData = String.format("[jlg-trace-id:%s] ", requestId);
			MDC.put("mdcData", mdcData); //Mapped Diagnostic Context (MDC)
	        ContentCachingRequestWrapper cachedRequest = null;
	        if (request instanceof HttpServletRequest) {
				// wrapper allows retrieval of request body in an ExceptionHandler
	        	cachedRequest = new ContentCachingRequestWrapper((jakarta.servlet.http.HttpServletRequest) request);
			}
	        MDC.put("jlg-trace-id",  UUID.randomUUID().toString());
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
