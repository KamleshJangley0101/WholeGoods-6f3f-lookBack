package com.jlg.gateway.wholegoods.configuration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.jlg.gateway.wholegoods.dto.picklist.IonTokenResponse;
import com.jlg.gateway.wholegoods.service.clients.IonClient;
import com.jlg.gateway.wholegoods.service.clients.SalesForceClient;

@Component
@EnableScheduling
public class WholegoodsCache {
	private static Logger LOG = LoggerFactory.getLogger(WholegoodsCache.class);
	
	@Autowired private SalesForceClient sfClient;
	@Autowired private IonClient ionClient;
	
	@Cacheable(value="IONTokenResponse", key="#key")
	public IonTokenResponse getIonTokenResponse(String key) {
		LOG.info("Get token response for key : " + key);
		return ionClient.getToken();
	}
	
	@CachePut(value="IONTokenResponse", key="#key")
	public IonTokenResponse cacheIonTokenResponse(String key, IonTokenResponse tokenResponse) {
		LOG.info("Manually caching token response for key : " + key);
		return tokenResponse;
	}

	@Cacheable(value="JWTToken", key="#key")
	public String getSFToken(String key) {
		LOG.info("Get token for key : " + key);
		return sfClient.getToken();
	}
	
	@CacheEvict(value="IONTokenResponse", key="#key")
    public void evictCachedIonToken(String key){
		LOG.info("evictCachedIonToken for key : " + key);
    }

	@CacheEvict(value="JWTToken", key="#key")
    public void evictCachedToken(String key){
		LOG.info("evictCachedToken for key : " + key);
    }
	
	@Scheduled(cron = "0 0 */2 * * ?")
	public void refreshTokenCache() {
		LOG.info("Refresh JWT Token Cache: ");
		evictCachedToken("SF");
		getSFToken("SF");
		evictCachedIonToken("ION");
		getIonTokenResponse("ION");
	}
}
