package com.jlg.gateway.wholegoods.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.apache.commons.lang3.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.DamARSearchProductJLGItem;
import com.jlg.gateway.wholegoods.dto.DamResponseDTO;
import com.jlg.gateway.wholegoods.service.clients.MachineService;
import com.jlg.gateway.wholegoods.vo.DamCachePartImage;
import com.jlg.gateway.wholegoods.vo.DamSearchResponseVO;
import com.jlg.gateway.wholegoods.vo.ImagesVO;
import com.jlg.gateway.wholegoods.vo.MachineImagesResponseVO;

/**
 * @author jhines This service interacts with the Azure Redis Cache 
 *
 */
@Service
public class RedisService {
	
	private static Logger LOG = LoggerFactory.getLogger(RedisService.class);
	
	@Autowired
    @Qualifier("redisTemplatePartImage")
    private RedisTemplate<String, DamCachePartImage> redisTemplatePartImage;
	@Autowired
    @Qualifier("redisTemplateMachineImages")
    private RedisTemplate<String, ImagesVO> redisTemplateMachineImages;
	@Autowired
    @Qualifier("redisTemplateARSearch")
    private RedisTemplate<String, DamResponseDTO> redisTemplateARSearch;
	@Autowired
    @Qualifier("redisTemplateARSearchProductJLG")
    private RedisTemplate<String, List<DamARSearchProductJLGItem>> redisTemplateARSearchProductJLG;
	@Autowired
    @Qualifier("redisTemplateJLGModels")
    private RedisTemplate<String, Map<String, String>> redisTemplateJLGModels;	
	
	
	@Autowired DamService damService;
	@Autowired MachineService machineService;
	@Value("${dams.host}")
    private String damsHost;
	@Value("${redis.enabled}")
    private boolean useRedis;
	
	public DamCachePartImage getPartImageFromRedis(String partNumber) {
		LOG.info("START - Calling getPartImageFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    DamCachePartImage partImage;
	    	    
		if (useRedis)
		{
			partImage = redisTemplatePartImage.opsForValue().get(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partNumber);	
			if (partImage == null) 
			{
				//Part Image was not found in Redis, call DAM Service and update cache.
				partImage = damService.getPartImageForRedis(partNumber);
				if (!partImage.isImageNotFound())
				{	
					LOG.info(String.format("Adding %s to Redis with redisTemplatePartImage", WholeGoodsConstants.PART_IMAGE_REDIS+":"+partNumber));
					redisTemplatePartImage.opsForValue().set(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partNumber, partImage, 14, TimeUnit.DAYS);
				}
				else
				{
					try 
					{
						redisTemplatePartImage.opsForValue().set(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partNumber, partImage, 1, TimeUnit.DAYS);
					    LOG.info("DAM0002 - DAM was searched but no image found so an empty object will be cached for 1 day for partNumber: "+ partNumber);
					}
					catch (Exception ex)
					{
						ex.printStackTrace();
						LOG.error("Error attempting put to redisTemplate" + ex.getMessage());
					}
									   
				}
			}
			if (!partImage.isImageNotFound())
			{
				partImage.setUrl(damService.getPartImageURLFromFragment(partImage.getUrlFragment(), false));			
			}			
		}
		else
		{
			DamSearchResponseVO response = damService.searchPartImage(partNumber);
			partImage = new DamCachePartImage(response.getPartSourceUrl(), response.isImageNotFound()); 
			if (!partImage.isImageNotFound())
			{
				partImage.setUrl(damService.getPartImageURLFromFragment(partImage.getUrlFragment(), false));			
			}	
		}
		
		 watch.stop();
		 LOG.info(String.format("Part Image will expire in %s days for partNumber %s", redisTemplatePartImage.getExpire(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partNumber, TimeUnit.DAYS), partNumber));
		 LOG.info(String.format("GetPartImageFromRedis call lapse time (ms): %s", watch.getTime()));
		return partImage;
	}
	
	public void updateExpirationForPartNumber(DamCachePartImage partImage) {
		LOG.error("Calling updateExpirationForPartNumber. PartNumber: "+ partImage.getPartNumber());
		partImage.setImageNotFound(true);
		partImage.setUrl("");
		redisTemplatePartImage.opsForValue().set(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partImage.getPartNumber(), partImage, 1, TimeUnit.DAYS);
	}
	
	public void removeFromRedisByPartNumber(DamCachePartImage partImage) {
		LOG.error("Calling removeFromRedisByPartNumber. PartNumber: "+ partImage.getPartNumber());
		redisTemplatePartImage.delete(WholeGoodsConstants.PART_IMAGE_REDIS+":"+partImage.getPartNumber());
	}
	
	public MachineImagesResponseVO getMachineImagesFromRedis(List<String> modelNumbers) {
		LOG.info("START - Calling getMachineImagesFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    List<ImagesVO> images = new ArrayList<ImagesVO>();
	    MachineImagesResponseVO responseVO;
	    //Remove duplicate values from request List
	    LOG.info("Request List size: " + modelNumbers.size());
	    List<String> modelNumbersWithoutDuplicates = modelNumbers.stream().distinct().collect(Collectors.toList());
	    LOG.info("Request List without Duplicates size: " + modelNumbersWithoutDuplicates.size());
	    List<String> modelNumbersNoDupsUpdated = setPublicationModel(modelNumbersWithoutDuplicates);
	    modelNumbersWithoutDuplicates = null;
	    
		if (useRedis)
		{				
			for (String modelNumber : modelNumbersNoDupsUpdated)
		    {
				ImagesVO image = redisTemplateMachineImages.opsForValue().get(WholeGoodsConstants.MACHINE_IMAGES_REDIS+":"+modelNumber);				
				if (image == null)
				{
					//Machine ImageVO was not found in Redis, call DAM Service and update cache.
					image = damService.searchMachineImages(modelNumber);
					redisTemplateMachineImages.opsForValue().set(WholeGoodsConstants.MACHINE_IMAGES_REDIS+":"+modelNumber, image, 14, TimeUnit.DAYS);	
				}
				if (!image.getHeroUrl().equals("404")) 
				{
					//Getting Machine Image fragment URL and appending the access key
					String urlImage = damService.getMachineImagesURLFromFragment(image.getImageUrl());
					String heroImage =  damService.getMachineImagesURLFromFragment(image.getHeroUrl());
					image.setImageUrl(urlImage);
					image.setHeroUrl(heroImage);
				}
				images.add(image);
		    }		
			responseVO = new MachineImagesResponseVO(images);
		}
		else
		{
			for (String modelNumber : modelNumbersNoDupsUpdated)
		    {									
				images.add(damService.searchMachineImages(modelNumber));
		    }
			responseVO = new MachineImagesResponseVO(images);
		}
				
		 watch.stop();
		 LOG.info(String.format("getMachineImagesFromRedis call lapse time (ms): %s", watch.getTime()));
		 return responseVO;
	}
	
	public DamResponseDTO arSearchFromRedis(String documentType, String product) {
		LOG.info("START - Calling arSearchFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    DamResponseDTO response;
	    List<DamARSearchProductJLGItem> damARSearchProductJLGItemTree;
	    
		if (useRedis)
		{
			damARSearchProductJLGItemTree = redisTemplateARSearchProductJLG.opsForValue().get(WholeGoodsConstants.AR_SEARCH_PRODUCT_JLG_TREE);
			if (damARSearchProductJLGItemTree == null || damARSearchProductJLGItemTree.isEmpty())
			{
				// Load Redis Cache with Product JLG Tree
				try 
				{					
					damARSearchProductJLGItemTree = damService.getARProductJLGTree();					
					redisTemplateARSearchProductJLG.opsForValue().set(WholeGoodsConstants.AR_SEARCH_PRODUCT_JLG_TREE, damARSearchProductJLGItemTree, 14, TimeUnit.DAYS);										
				    LOG.info("DAM0003 - Redis was search and no ProductJLG Tree was found, set and will be cached for 2 weeks");
				}
				catch (Exception ex)
				{
					ex.printStackTrace();
					LOG.error("Error attempting put to redisTemplate" + ex.getMessage());
				}
				
				response = getSearchArResponse(damARSearchProductJLGItemTree, documentType, product);
				//This method can't be called until all URLS in response are broken into fragments. getSearchArResponseRedis(damARSearchProductJLGItemTree, documentType, product);
			}
			else 
			{
				response = getSearchArResponse(damARSearchProductJLGItemTree, documentType, product);	
				//This method can't be called until all URLS in response are broken into fragments. getSearchArResponseRedis(damARSearchProductJLGItemTree, documentType, product);
			}							
		}
		else
		{
			//make the new API call to get ProductJLG searchable field treeNodeId by label
			damARSearchProductJLGItemTree = damService.getARProductJLGTree();
			response = getSearchArResponse(damARSearchProductJLGItemTree, documentType, product);
		}
		
		 watch.stop();
		 LOG.info(String.format("arSearchFromRedis call lapse time (ms): %s", watch.getTime()));
		 return response;
	}
	
	//Saving this method for the future, requires more time to create fragments of ALL urls per AR search.
	/*
	private DamResponseDTO getSearchArResponseRedis(List<DamARSearchProductJLGItem> damARSearchProductJLGItemTree, String documentType, String product)
	{
		DamResponseDTO response = redisTemplateARSearch.opsForValue().get(WholeGoodsConstants.AR_SEARCH_REDIS+":"+documentType+":"+product);
		if (response == null)
		{
			int productJLGItemTreeNodeId = 0;
			//Loop over until finding label that matches freeText and break with treeNodeId.
			for (DamARSearchProductJLGItem item : damARSearchProductJLGItemTree) 
			{
				if (product.equals(item.getLabel())) {
					productJLGItemTreeNodeId = item.getTreeNodeId();
					break;
				}
			}						
			
			response = damService.searchAR(documentType, Integer.toString(productJLGItemTreeNodeId), product);	
			LOG.info(String.format("Adding %s to Redis with redisTemplateARSearch", WholeGoodsConstants.AR_SEARCH_REDIS+":"+documentType+":"+product));
			redisTemplateARSearch.opsForValue().set(WholeGoodsConstants.AR_SEARCH_REDIS+":"+documentType+":"+product, response, 14, TimeUnit.DAYS);
			return response;
		}
		else
		{
			//method to get access and parse fragment
			return response;
		}
	}
	*/
	
	/*
	 * This method is attempting to get a Map from Redis that is managed by the Machine service.
	 */	
	public Map<String, String> getJlgModelsFromRedis() {
		LOG.info("START - Calling getJlgModelsFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    
	    Map<String, String> jlgModelMap = new HashMap<String, String>();
	    
		if (useRedis)
		{
			jlgModelMap = redisTemplateJLGModels.opsForValue().get(WholeGoodsConstants.JLG_MODELS_REDIS);
			if (jlgModelMap == null || jlgModelMap.isEmpty())
			{
				// Load Redis Cache with JLG Models from the Machine Service
				try 
				{
					jlgModelMap = machineService.getJLGModelsMap();
				}
				catch (Exception ex)
				{
					ex.printStackTrace();
					LOG.error("Error attempting put to redisTemplate" + ex.getMessage());
				}
			}						
		}
		else
		{
			jlgModelMap = machineService.getJLGModelsMap();
		}
		
		 watch.stop();
		 LOG.info(String.format("getJlgModelsFromRedis call lapse time (ms): %s", watch.getTime()));
		 return jlgModelMap;
	}
	/**
	 * New method to updating the model value on the fly to the publication value, if the XA value was passed in.
	 * @param modelNumbersWithoutDuplicates
	 * @return
	 */
	private List<String> setPublicationModel(List<String> modelNumbersWithoutDuplicates)
	{
		List<String> modelNumbersNoDupsUpdated = new ArrayList<String>();
		Map<String, String> jlgModelMap = getJlgModelsFromRedis();		
		for (String model : modelNumbersWithoutDuplicates)
		{
			if(jlgModelMap.get(model) == null) 
			{
				modelNumbersNoDupsUpdated.add(model);
			}
			else
			{
				modelNumbersNoDupsUpdated.add(jlgModelMap.get(model));
			}
		}
		return modelNumbersNoDupsUpdated;
	}
	   	
	
	private DamResponseDTO getSearchArResponse(List<DamARSearchProductJLGItem> damARSearchProductJLGItemTree, String documentType, String product)
	{
		int productJLGItemTreeNodeId = 0;
		//Loop over until finding label that matches freeText and break with treeNodeId.
		for (DamARSearchProductJLGItem item : damARSearchProductJLGItemTree) 
		{
			if (product.equals(item.getLabel())) {
				productJLGItemTreeNodeId = item.getTreeNodeId();
				break;
			}
		}
		
		DamResponseDTO response = damService.searchAR(documentType, Integer.toString(productJLGItemTreeNodeId), product);		
		return response;
	}
	   			
}
