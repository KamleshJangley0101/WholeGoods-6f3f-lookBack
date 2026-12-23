package com.jlg.gateway.wholegoods.configuration;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import com.jlg.gateway.wholegoods.dto.DamARSearchProductJLGItem;
import com.jlg.gateway.wholegoods.dto.DamResponseDTO;
import com.jlg.gateway.wholegoods.vo.DamAccessTokenVO;
import com.jlg.gateway.wholegoods.vo.DamCachePartImage;
import com.jlg.gateway.wholegoods.vo.ImagesVO;

@Configuration
public class RedisConfig {

    @Bean
    RedisCacheConfiguration cacheConfiguration() {
	    return RedisCacheConfiguration.defaultCacheConfig()
	      .entryTtl(Duration.ofDays(14));	      
	}
	
	@Bean
	RedisTemplate<String, DamCachePartImage> redisTemplatePartImage(RedisConnectionFactory connectionFactory) {
	    RedisTemplate<String, DamCachePartImage> redisTemplatePartImage = new RedisTemplate<>();
	    redisTemplatePartImage.setConnectionFactory(connectionFactory);
	    redisTemplatePartImage.setKeySerializer(new StringRedisSerializer());
	    redisTemplatePartImage.setHashKeySerializer(new StringRedisSerializer());
	    redisTemplatePartImage.afterPropertiesSet();
	    return redisTemplatePartImage;
	}

	
	@Bean
	RedisTemplate<String, ImagesVO> redisTemplateMachineImages(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, ImagesVO> redisTemplateMachineImages = new RedisTemplate<>();
		redisTemplateMachineImages.setConnectionFactory(connectionFactory);
		redisTemplateMachineImages.setKeySerializer(new StringRedisSerializer());
		redisTemplateMachineImages.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateMachineImages.afterPropertiesSet();
	    return redisTemplateMachineImages;
	}

    @Bean
    RedisTemplate<String, DamResponseDTO> redisTemplateARSearch(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, DamResponseDTO> redisTemplateARSearch = new RedisTemplate<>();
		redisTemplateARSearch.setConnectionFactory(connectionFactory);
		redisTemplateARSearch.setKeySerializer(new StringRedisSerializer());
		redisTemplateARSearch.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateARSearch.afterPropertiesSet();
	    return redisTemplateARSearch;
	}
    
    @Bean
    RedisTemplate<String, List<DamARSearchProductJLGItem>> redisTemplateARSearchProductJLG(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, List<DamARSearchProductJLGItem>> redisTemplateARSearchProductJLG = new RedisTemplate<>();
		redisTemplateARSearchProductJLG.setConnectionFactory(connectionFactory);
		redisTemplateARSearchProductJLG.setKeySerializer(new StringRedisSerializer());
		redisTemplateARSearchProductJLG.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateARSearchProductJLG.afterPropertiesSet();
	    return redisTemplateARSearchProductJLG;
	}
    
    @Bean
    RedisTemplate<String, Map<String, String>> redisTemplateJLGModels(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, Map<String, String>> redisTemplateJLGModels = new RedisTemplate<>();
		redisTemplateJLGModels.setConnectionFactory(connectionFactory);
		redisTemplateJLGModels.setKeySerializer(new StringRedisSerializer());
		redisTemplateJLGModels.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateJLGModels.afterPropertiesSet();
	    return redisTemplateJLGModels;
	}
    
    @Bean
    RedisTemplate<String, DamAccessTokenVO> redisTemplateDamAccessToken(RedisConnectionFactory connectionFactory) {
		RedisTemplate<String, DamAccessTokenVO> redisTemplateDamAccessToken = new RedisTemplate<>();
		redisTemplateDamAccessToken.setConnectionFactory(connectionFactory);
		redisTemplateDamAccessToken.setKeySerializer(new StringRedisSerializer());
		redisTemplateDamAccessToken.setHashKeySerializer(new StringRedisSerializer());
		redisTemplateDamAccessToken.afterPropertiesSet();
	    return redisTemplateDamAccessToken;
	}
}
