package com.jlg.gateway.wholegoods.dto;

import java.util.HashMap;
import java.util.Map;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;


@Component
public class DamAccessKey {

	private static Map<Long, SecurityCacheDTO> store = new HashMap<Long, SecurityCacheDTO>();
	static {
		store.put(1L, new SecurityCacheDTO(1, ""));
	}

	@CachePut(value="securityCache", key="#id")
	public SecurityCacheDTO putSecurityCache(long id, String newAccessKey)
	{
		SecurityCacheDTO cache = store.get(id);
		cache.setAccessKey(newAccessKey);
		return cache;
	}
	
	@Cacheable(value="securityCache", key="#id")
	public SecurityCacheDTO getSecurityCache(long id) 
	{	
		SecurityCacheDTO cache = store.get(id);
		return cache;
	}

	@CacheEvict(value="securityCache", key="#id")
    public void evictSecurityCache(long id){
    }		
}
