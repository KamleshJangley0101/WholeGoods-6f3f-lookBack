package com.jlg.gateway.wholegoods.dto;

import java.util.HashMap;
import java.util.Map;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;


@Component
public class DamAccessKeyV5 {

	private static Map<Long, SecurityCacheV5DTO> store = new HashMap<Long, SecurityCacheV5DTO>();
	private static final String DAM_V5_ACCESS_TOKEN = "DAM_V5_ACCESS_TOKEN";
	static {
		store.put(1L, new SecurityCacheV5DTO(1, ""));
	}

	@CachePut(value=DAM_V5_ACCESS_TOKEN, key="#id")
	public SecurityCacheV5DTO putSecurityCacheV5(long id, String newAccessKey)
	{
		SecurityCacheV5DTO cache = store.get(id);
		cache.setAccessKey(newAccessKey);
		return cache;
	}
	
	@Cacheable(value=DAM_V5_ACCESS_TOKEN, key="#id")
	public SecurityCacheV5DTO getSecurityCacheV5(long id) 
	{	
		SecurityCacheV5DTO cache = store.get(id);
		return cache;
	}

	@CacheEvict(value=DAM_V5_ACCESS_TOKEN, key="#id")
    public void evictSecurityCacheV5(long id){
    }		
}
