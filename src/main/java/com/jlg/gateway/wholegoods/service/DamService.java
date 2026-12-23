package com.jlg.gateway.wholegoods.service;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.SSLException;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.Gson;
import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.dto.DamARSearchProductJLGItem;
import com.jlg.gateway.wholegoods.dto.DamAssetItem;
import com.jlg.gateway.wholegoods.dto.DamAssetMetaField;
import com.jlg.gateway.wholegoods.dto.DamAssetMetaOption;
import com.jlg.gateway.wholegoods.dto.DamAssetSearchResponse;
import com.jlg.gateway.wholegoods.dto.DamItemDTO;
import com.jlg.gateway.wholegoods.dto.DamManualMetadataItem;
import com.jlg.gateway.wholegoods.dto.DamManualMetadataResponse;
import com.jlg.gateway.wholegoods.dto.DamResponseDTO;
import com.jlg.gateway.wholegoods.email.EmailUtilCore;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import com.jlg.gateway.wholegoods.vo.DamAccessTokenVO;
import com.jlg.gateway.wholegoods.vo.DamCachePartImage;
import com.jlg.gateway.wholegoods.vo.DamJLGManualResponse;
import com.jlg.gateway.wholegoods.vo.DamSearchArFacetField;
import com.jlg.gateway.wholegoods.vo.DamSearchArRequest;
import com.jlg.gateway.wholegoods.vo.DamSearchManualMetadataFacetField;
import com.jlg.gateway.wholegoods.vo.DamSearchManualMetadataRequest;
import com.jlg.gateway.wholegoods.vo.DamSearchResponseVO;
import com.jlg.gateway.wholegoods.vo.ImagesVO;

import reactor.core.publisher.Mono;

@Service
public class DamService {

    private static final Logger LOG = LoggerFactory.getLogger(DamService.class);
    private static final String IMAGE_TYPE = "4";
    private static final String ZIP_TYPE = "11";
    private static final String AR_DROID = "_Droid";
    private static final String AR_IOS = "_IOS";
    private static final String HERO = "_HERO";
    private static final String DECAL = "Decal";
    private static final String MACHINE = "Machine";
    private static final String ACCESSORY = "Accessory";
    private static final String CATEGORY_SEARCH_KEY = "category";

    final EmailUtilCore emailService;
    final WebClient webClient;
    final WebClient webClientV5;
    final WebClient webGenericClient;
    final RedisTemplate<String, DamAccessTokenVO> redisTemplateDamAccessToken;
    
    @Value("${dams.host}")
    private String damsHost;
    @Value("${dams.v5.host}")
    private String damsV5Host;
    @Value("${dams.service.getAccessKey}")
    private String getAccessKeyUrl;
    @Value("${dams.service.getAccessKey.v5}")
    private String getAccessKeyUrlV5;
    @Value("${dams.service.search}")
    private String searchUrl;
    @Value("${dams.service.search.v5}")
    private String searchUrlV5;
    @Value("${dams.username}")
    private String username;
    @Value("${dams.password}")
    private String password;
    @Value("${dams.service.tree.node.v5}")
    private String treeNodeUrlV5;
    @Value("${dams.service.arserach.documentType.guid}")
    private String arSearchDocumentTypeGuid;
    @Value("${dams.service.arserach.documentType.itemId}")
    private String arSearchDocumentTypeItemId;
    @Value("${dams.service.arserach.documentType.decal.id}")
    private String arSearchDocumentTypeDecalId;
    @Value("${dams.service.arserach.documentType.decal.treeNodeId}")
    private String arSearchDocumentTypeDecalTreeNodeId;
    @Value("${dams.service.arserach.documentType.decal.category}")
    private String[] arSearchDocumentTypeDecalCategory;
    @Value("${dams.service.arserach.documentType.accessory.id}")
    private String arSearchDocumentTypeAccessoryId;
    @Value("${dams.service.arserach.documentType.accessory.treeNodeId}")
    private String arSearchDocumentTypeAccessoryTreeNodeId;
    @Value("${dams.service.arserach.documentType.machine.id}")
    private String arSearchDocumentTypeMachineId;
    @Value("${dams.service.arserach.documentType.machine.treeNodeId}")
    private String arSearchDocumentTypeMachineTreeNodeId;    
    @Value("${dams.service.arserach.productJLG.guid}")
    private String arSearchProductJLGGuid;
    @Value("${dams.service.arserach.productJLG.itemId}")
    private String arSearchProductJLGItemId;


	@Value("${dams.service.manualsearch.manualLanguage.guid}")
    private String manualSearchManualLanguageGuid;
    @Value("${dams.service.manualsearch.modelSeriesJLG.guid}")
    private String manualSearchModelSeriesJLGGuid;
    @Value("${dams.service.manualsearch.pvc.guid}")
    private String manualSearchPvcGuid;
    @Value("${dams.service.manualsearch.modelNumberJLG.guid}")
    private String manualSearchModelNumberJLGGuid;
    @Value("${dams.service.manualsearch.marketingBrand.guid}")
    private String manualSearchMarketingBrandGuid;
    @Value("${dams.service.manualsearch.safetyApprovalNote.guid}")
    private String manualSearchSafetyApprovalNoteGuid;
    @Value("${dams.service.manualsearch.legalApprovalNote.guid}")
    private String manualSearchLegalApprovalNoteGuid;
    @Value("${dams.service.manualsearch.revision.guid}")
    private String manualSearchRevisionGuid;
    @Value("${dams.service.manualsearch.safetySpecification.guid}")
    private String manualSearchSafetySpecificationGuid;
    @Value("${dams.service.manualsearch.productCode.guid}")
    private String manualSearchProductCodeGuid;
    @Value("${dams.service.manualsearch.manualType.guid}")
    private String manualSearchManualTypeGuid;
    @Value("${dams.service.manualsearch.techPubFileName.guid}")
    private String manualSearchTechPubFileNameGuid;
    @Value("${dams.service.manualsearch.techPubPartNumber.guid}")
    private String manualSearchTechPubPartNumberGuid;
    @Value("${dams.service.manualsearch.modelTypeJLG.guid}")
    private String manualSearchModelTypeJLGGuid;
	@Value("${dams.service.manualsearch.documentType.guid}")
	private String manualSearchDocumentTypeGuid;
	@Value("${dams.service.manualsearch.serialNumberRangeStart.guid}")
	private String manualSearchSerialNumberRangeStartGuid;
	@Value("${dams.service.manualsearch.serialNumberRangeEnd.guid}")
	private String manualSearchSerialNumberRangeEndGuid;
	@Value("${redis.enabled}")
    private boolean useRedis;

    public DamService(WebClientFactory webClientFactory, @Qualifier("emailUtilCore") EmailUtilCore emailService, RedisTemplate<String, DamAccessTokenVO> redisTemplateDamAccessToken) throws SSLException {
        this.webClient = webClientFactory.createDamWebClient();
        this.webClientV5 = webClientFactory.createDamV5WebClient();
        this.webGenericClient = webClientFactory.createGenericWebClient();
        this.emailService = emailService;
        this.redisTemplateDamAccessToken = redisTemplateDamAccessToken; 
    }
   /*
    * 
    * public DamService(WebClientFactory webClientFactory, @Qualifier("emailUtilCore") EmailUtilCore emailService,
                      DamAccessKey accessKeyCache, DamAccessKeyV5 accessKeyCacheV5, RedisTemplate<String, DamAccessTokenVO> redisTemplateDamAccessToken) throws SSLException {
        this.webClient = webClientFactory.createDamWebClient();
        this.webClientV5 = webClientFactory.createDamV5WebClient();
        this.webGenericClient = webClientFactory.createGenericWebClient();
        this.emailService = emailService;
        this.accessKeyCache = accessKeyCache;
        this.accessKeyCacheV5 = accessKeyCacheV5;
        this.redisTemplateDamAccessToken = redisTemplateDamAccessToken; 
    }
    
    public String getAccessKeyV5(boolean hasExpired) {       
        try
        {
	        if (!hasExpired) {
	        	try 
	        	{
	        		// Get Access Key from in-memory storage
	        		if(StringUtils.isBlank(accessKeyCacheV5.getSecurityCacheV5(1L).getAccessKey()))
	        		{
	        			LOG.info("Found a Blank accessToken cached, replace with good one.");
	        			return callGetAccessToken();
	        		}
	        		else 
	        		{
	        			LOG.info("Getting Access Key V5 from Redis Cache");
	        			return accessKeyCacheV5.getSecurityCacheV5(1L).getAccessKey();
	        		}	        		
	        	} catch (Exception ex)
	        	{
	        		LOG.error("Attempt to get Access Token for v5 but was not in memory, so getting it now.");
                    return callGetAccessToken();
	        	}
	        } else {	            
	        		return callGetAccessToken();	                
	          }    
        }
        catch(Exception ex)
        {
        	return callGetAccessToken();
        }
    }
    */
    
    public DamResponseDTO searchAR(String documentType, String productJLGItemTreeNodeId, String freeText) {
        LOG.info("searchAR V5");  
        DamAssetSearchResponse damResponse = null;
        ResponseEntity<DamAssetSearchResponse> response = null;
        ObjectMapper objectMapper = new ObjectMapper();
        try
        {
        	DamSearchArRequest request = this.buildSearchArRequest(documentType, productJLGItemTreeNodeId);
        	String jsonRequest = objectMapper.writeValueAsString(request);
    		response = webClientV5.post()
    					.uri(searchUrlV5)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(false))
    					.body(Mono.just(jsonRequest), String.class)    					
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
            filterSearchArResponse(damResponse, documentType, freeText);
            return mapNewDamResponseToOldForSearchAR(damResponse);
        }
        catch(Exception ex)
        {
        	DamSearchArRequest request = this.buildSearchArRequest(documentType, productJLGItemTreeNodeId);
    		response = webClientV5.post()
    					.uri(searchUrlV5)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(true))
    					.body(Mono.just(new Gson().toJson(request)), String.class)    					
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
            filterSearchArResponse(damResponse, documentType, freeText);
            return mapNewDamResponseToOldForSearchAR(damResponse);
        }
    }

    /**
     * Splits the DAM search result items into images and zips for AR search.
     * Shared by the primary and the retry (refreshed access key) paths of searchAR
     * so both apply the same filtering rules.
     */
    private void filterSearchArResponse(DamAssetSearchResponse damResponse, String documentType, String freeText) {
        List<DamAssetItem> images = new ArrayList<>();
        List<DamAssetItem> zips = new ArrayList<>();

        // Loop over the items, based on type add to specific list
        for (DamAssetItem item : damResponse.getItems()) {
            // Use assetType to determine which type of item
            if (IMAGE_TYPE.equals(item.getAssetType())) {
            	LOG.debug("Title = " + item.getTitle());
            	if(StringUtils.isNotBlank(item.getTitle()) &&
            			(item.getTitle().equals(freeText) || item.getTitle().equals(freeText+HERO))
            	   )
            	{
            		// Add only HERO to image list
                    images.add(item);
            	}else if(DECAL.equals(documentType))
            	{
            		//Add all images for Decal regardless of title value
            		images.add(item);
            	}
            } else if (ZIP_TYPE.equals(item.getAssetType())) {
            	if(StringUtils.isNotBlank(item.getTitle()) &&
            			(item.getTitle().equals(freeText+AR_DROID) || item.getTitle().equals(freeText+AR_IOS))
            	   )
            	{
            		// Add to zip list
                    zips.add(item);
            	}
            }
        }
        damResponse.setImages(images);
        damResponse.setZips(zips);
    }

	public List<DamJLGManualResponse> searchManualMetadata(boolean allManuals) {

		DamManualMetadataResponse damResponse = null;
		ResponseEntity<DamManualMetadataResponse> response = null;
		ObjectMapper objectMapper = new ObjectMapper();
		try {
			DamSearchManualMetadataRequest request = this.buildSearchManualMetadataRequest(allManuals);
			String jsonRequest = objectMapper.writeValueAsString(request);
			LOG.info((allManuals?"getAllManualsMetadata": "getManualsMetadata") + " Request: " + jsonRequest);

			response = webClientV5.post()
					.uri(searchUrlV5)
					.header("Content-Type", "application/json")
					.header("Authorization", "AccessKey " + this.getAccessKeyV5(false))
					.body(Mono.just(jsonRequest), String.class)
					.retrieve()
					.toEntity(DamManualMetadataResponse.class)
					.block();
			damResponse = Objects.requireNonNull(response).getBody();
			return mapDamResponseToManualResponse(damResponse);
		} catch(Exception ex) {
			DamSearchManualMetadataRequest request = this.buildSearchManualMetadataRequest(allManuals);
			String jsonRequest;
			try {
				jsonRequest = objectMapper.writeValueAsString(request);
			} catch (Exception e) {
				LOG.error(WholeGoodsConstants.DAM_MANUALMETADATA_SERVICE + " Failed to serialize manual metadata request", ex);
				throw new ServiceException(new ErrorMessage(500, WholeGoodsConstants.APP_NAME, WholeGoodsConstants.DAM_MANUALMETADATA_SERVICE,
						"Failed to serialize manual metadata request.", "500", null));
			}

			response = webClientV5.post()
					.uri(searchUrlV5)
					.header("Content-Type", "application/json")
					.header("Authorization", "AccessKey " + this.getAccessKeyV5(true))
					.body(Mono.just(jsonRequest), String.class)
					.retrieve()
					.toEntity(DamManualMetadataResponse.class)
					.block();
			damResponse = Objects.requireNonNull(response).getBody();
			return mapDamResponseToManualResponse(damResponse);
		}
	}

	  private List<DamJLGManualResponse> mapDamResponseToManualResponse(DamManualMetadataResponse damResponse) {
        List<DamJLGManualResponse> manualResponses = new ArrayList<>();

        if (damResponse == null || damResponse.getItems() == null) {
            return manualResponses;
        }

        for (DamManualMetadataItem item : damResponse.getItems()) {
            try {
                DamJLGManualResponse manual = new DamJLGManualResponse();

                // Map basic fields
                manual.setName(item.getTitle() != null ? item.getTitle() : "");
                manual.setDownloadUrl(item.getSourceUrl() != null ? item.getSourceUrl() : "");
                manual.setLastModifiedDate(item.getLastModified() != null ? item.getLastModified() : "");
                manual.setAssetId(item.getAssetId());
                manual.setFileSize(item.getFileSize());

                // Map additionalMetadata if present - use injected properties
                if (item.getAdditionalMetadata() != null) {
                    Map<String, DamAssetMetaField> metadata = item.getAdditionalMetadata();

                    manual.setManualLanguage(extractLabelsFromMetadata(metadata, manualSearchManualLanguageGuid));
                    manual.setModelSeriesJLG(extractLabelsFromMetadata(metadata, manualSearchModelSeriesJLGGuid));
                    manual.setPvc(extractValueFromMetadata(metadata, manualSearchPvcGuid));
                    manual.setModelNumberJLG(extractLabelsFromMetadata(metadata, manualSearchModelNumberJLGGuid));
                    manual.setMarketingBrand(extractLabelsFromMetadata(metadata, manualSearchMarketingBrandGuid));
                    manual.setSafetyApprovalNote(extractValueFromMetadata(metadata, manualSearchSafetyApprovalNoteGuid));
                    manual.setLegalApprovalNote(extractValueFromMetadata(metadata, manualSearchLegalApprovalNoteGuid));
                    manual.setRevision(extractValueFromMetadata(metadata, manualSearchRevisionGuid));
                    manual.setSafetySpecification(extractLabelsFromMetadata(metadata, manualSearchSafetySpecificationGuid));
                    manual.setProductCode(extractLabelsFromMetadata(metadata, manualSearchProductCodeGuid));
                    manual.setManualType(extractLabelsFromMetadata(metadata, manualSearchManualTypeGuid));
                    manual.setTechPubPartNumber(extractValueFromMetadata(metadata, manualSearchTechPubPartNumberGuid));
                    manual.setTechPubFileName(extractValueFromMetadata(metadata, manualSearchTechPubFileNameGuid));
                    manual.setModelTypeJLG(extractLabelsFromMetadata(metadata, manualSearchModelTypeJLGGuid));
					manual.setserialNumberRangeStart(extractValueFromMetadata(metadata, manualSearchSerialNumberRangeStartGuid));
					manual.setserialNumberRangeEnd(extractValueFromMetadata(metadata, manualSearchSerialNumberRangeEndGuid));
                }

                manualResponses.add(manual);
            } catch (Exception ex) {
                LOG.error("Error mapping manual metadata for item: " + item.getItemId(), ex);
                // Continue processing other items
            }
        }

        return manualResponses;
    }
	private List<String> extractLabelsFromMetadata(Map<String, DamAssetMetaField> metadata, String key) {
		List<String> labels = new ArrayList<>();

		if (metadata == null || !metadata.containsKey(key)) {
			return labels;
		}

		DamAssetMetaField metaField = metadata.get(key);
		if (metaField == null || metaField.getValues() == null) {
			return labels;
		}

		for (DamAssetMetaOption option : metaField.getValues()) {
			if (option != null && option.getLabel() != null) {
				labels.add(option.getLabel());
			}
		}

		return labels;
	}

	private String extractValueFromMetadata(Map<String, DamAssetMetaField> metadata, String key) {
		if (metadata == null || !metadata.containsKey(key)) {
			return "";
		}

		DamAssetMetaField metaField = metadata.get(key);
		if (metaField == null || metaField.getValue() == null) {
			return "";
		}

		return metaField.getValue();
	}

    public List<DamARSearchProductJLGItem> getARProductJLGTree() {
        LOG.info("getARProductJLGTree V5"); 
        DamAssetSearchResponse damResponse = null;
        ResponseEntity<DamAssetSearchResponse> response = null;
        try
        {
    		response = webClientV5.get()
    					.uri(treeNodeUrlV5+arSearchProductJLGItemId)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(false))
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
    		List<DamARSearchProductJLGItem> damARSearchProductJLGItemTree = new ArrayList<>();
    		
            for (DamAssetItem item : damResponse.getItems()) 
            {
            	DamARSearchProductJLGItem productItem = new DamARSearchProductJLGItem();
            	productItem.setId(item.getId());
            	productItem.setLabel(item.getLabel());
            	productItem.setTreeNodeId(item.getTreeNodeId());
            	damARSearchProductJLGItemTree.add(productItem);
            }
            
            return damARSearchProductJLGItemTree;                       
        }
        catch(Exception ex)
        {
        	response = webClientV5.get()
					.uri(treeNodeUrlV5+arSearchProductJLGItemId)
					.header("Content-Type", "application/json")
					.header("Authorization", "AccessKey "+this.getAccessKeyV5(true))    							
					.retrieve()
					.toEntity(DamAssetSearchResponse.class)
					.block();
			damResponse = Objects.requireNonNull(response).getBody();
			List<DamARSearchProductJLGItem> damARSearchProductJLGItemTree = new ArrayList<>();
			
	        for (DamAssetItem item : damResponse.getItems()) 
	        {
	        	DamARSearchProductJLGItem productItem = new DamARSearchProductJLGItem();
	        	productItem.setId(item.getId());
	        	productItem.setLabel(item.getLabel());
	        	productItem.setTreeNodeId(item.getTreeNodeId());
	        	damARSearchProductJLGItemTree.add(productItem);
	        }
	        return damARSearchProductJLGItemTree;	
        }
    }
    
    private DamResponseDTO mapNewDamResponseToOldForSearchAR(DamAssetSearchResponse newResponse)
    {
    	DamResponseDTO oldResponse = new DamResponseDTO();    	
    	List<DamItemDTO> images = new ArrayList<DamItemDTO>();
    	List<DamItemDTO> zips = new ArrayList<DamItemDTO>();
    	for (DamAssetItem newAsset : newResponse.getImages())
    	{
    		DamItemDTO oldAsset = new DamItemDTO();
    		oldAsset.setDownloadSource(newAsset.getSourceUrl());
    		oldAsset.setThumb(newAsset.getThumbnailUrl());
    		oldAsset.setImagePreview(newAsset.getThumbnailUrl());
    		oldAsset.setAssetType(newAsset.getAssetType());
    		oldAsset.setItemId(newAsset.getItemId());
    		oldAsset.setAssetId(newAsset.getAssetId());
    		oldAsset.setName(newAsset.getTitle());
    		oldAsset.setImportDate(newAsset.getUploadDate());
    		oldAsset.setDeleted(newAsset.isDeleted());
    		oldAsset.setPublicViewable(true);
    		oldAsset.setImageNotFound(false);
    		images.add(oldAsset);
    	}
    	oldResponse.setImages(images);
    	
    	for (DamAssetItem newAsset : newResponse.getZips())
    	{
    		DamItemDTO oldAsset = new DamItemDTO();
    		oldAsset.setDownloadSource(newAsset.getSourceUrl());
    		oldAsset.setAssetType(newAsset.getAssetType());
    		oldAsset.setItemId(newAsset.getItemId());
    		oldAsset.setAssetId(newAsset.getAssetId());
    		oldAsset.setName(newAsset.getTitle());
    		oldAsset.setImportDate(newAsset.getUploadDate());
    		oldAsset.setDeleted(newAsset.isDeleted());
    		oldAsset.setPublicViewable(true);
    		oldAsset.setImageNotFound(false);
    		zips.add(oldAsset);
    	}
    	oldResponse.setZips(zips);
    	return oldResponse;
    }
    
    public DamSearchResponseVO searchPartImage(String freeText) {
        LOG.info("searchPartImage V5 with freeText: "+ freeText);  
        DamAssetSearchResponse damResponse = null;
        ResponseEntity<DamAssetSearchResponse> response = null;
        try
        {
    		JSONObject requestBody = new JSONObject();
    		requestBody.put("freeText", freeText);
    		requestBody.put("count", 1000);
         
    		response = webClientV5.post()
    					.uri(searchUrlV5)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(false))
    					.body(Mono.just(requestBody.toString()), String.class)    					
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
    		DamAssetItem item = getCorrectPartImage(damResponse.getItems());
    		return new DamSearchResponseVO(item.getSourceUrl(), false);                              
        }
        catch(Exception ex)
        {
        	LOG.warn("Caught Exception calling searchPartImageEx, try again with new access key.");
        	try
        	{
        		JSONObject requestBody = new JSONObject();
        		requestBody.put("freeText", freeText);
        		requestBody.put("count", 1000);
             
        		response = webClientV5.post()
        					.uri(searchUrlV5)
        					.header("Content-Type", "application/json")
        					.header("Authorization", "AccessKey "+this.getAccessKeyV5(true))
        					.body(Mono.just(requestBody.toString()), String.class)    					
        					.retrieve()
        					.toEntity(DamAssetSearchResponse.class)
        					.block();
        		damResponse = Objects.requireNonNull(response).getBody();
        		DamAssetItem item = getCorrectPartImage(damResponse.getItems());
        		return new DamSearchResponseVO(item.getSourceUrl(), false);	
        	} catch (WebClientResponseException wcrex) 
        	{
        		LOG.error("Caught Exception calling searchPartImageEx the second time. Error HTTP Code: "+ wcrex.getStatusCode().value() +". Response Body: "+ wcrex.getResponseBodyAsString());
        		return new DamSearchResponseVO("", true); 
            } catch (Exception nex) 
        	{
            	LOG.error("Caught Exception calling searchPartImageEx the second time. Message: "+ nex.getMessage());
            	return new DamSearchResponseVO("", true); 
            }	
        }        
    }
    
    public byte[] getPartImageFromURLV5(DamCachePartImage partImage)
    {
    	try
    	{
    		LOG.info("Getting byte[] for url: "+partImage.getUrl());
    		return webGenericClient.get()
                    .uri(partImage.getUrl())
                    .retrieve()             
                    .bodyToMono(byte[].class)
                    .block();
    	} catch(Exception ex)
    	{
    		LOG.error("Error getting Part Image with URL, getting new access key and attempting again.");
    		return webGenericClient.get()
                    .uri(this.getPartImageURLFromFragment(partImage.getUrlFragment(), true))
                    .retrieve()             
                    .bodyToMono(byte[].class)
                    .block();
    	}        
    }
    
    public byte[] getMachineImageFromURLV5(String url)
    {

    	try
    	{
   		LOG.info("Getting byte[] for url: "+url);
   		return webGenericClient.get()
                   .uri(url)
                   .retrieve()
                   .bodyToMono(byte[].class)
                   .block();
    	} catch(Exception ex)
    	{
    		LOG.error("Error getting Part Image with URL, getting new access key and attempting again.");
    		return webGenericClient.get()
                    .uri(this.getMachineImagesURLFromFragmentNewKey(url))
                    .retrieve()             
                    .bodyToMono(byte[].class)
                    .block();
    	}        
    }
    
    public String getPartImageURLFromFragment(String urlFragment, boolean useNewAccessToken)
    {
    	String staticAccessKey = "&accessKey="+this.getAccessKeyV5(useNewAccessToken);
    	return String.format(urlFragment, damsV5Host +"/LegacyService/api/assetstream/", staticAccessKey);
    }
    
    public DamCachePartImage getPartImageForRedis(String partNumber) 
	{		
		LOG.info("Start - Calling getPartImageForRedis method.");		  
		DamSearchResponseVO response = this.searchPartImage(partNumber);		 
		try 
		{			
			if (StringUtils.isBlank(response.getPartSourceUrl())) 
			{
				return new DamCachePartImage(partNumber, "", true);
			}
			else
			{
				String decodedString = URLDecoder.decode(response.getPartSourceUrl(), "UTF-8");
				String[] urlArray = decodedString.split("/");	   
			    String[] parameterSA = urlArray[(urlArray.length-1)].split("\\&");
			    String partImageUri = parameterSA[0];		
				//--------Storing DAM Cache URL Fragment
			    StringBuffer imageUrlCacheSB = new StringBuffer();
			    imageUrlCacheSB.append("%s");
				imageUrlCacheSB.append(partImageUri);
				imageUrlCacheSB.append("%s");					 
				return new DamCachePartImage(partNumber, imageUrlCacheSB.toString(), response.isImageNotFound());
			}
			
		} catch (UnsupportedEncodingException e) {
			e.printStackTrace();
			throw new ServiceException(new ErrorMessage(500, WholeGoodsConstants.APP_NAME, WholeGoodsConstants.DAM_SEARCH_SERVICE,"Get Part Image for Redis failed.", "400", null));
		}
		
	}
    
    private DamAssetItem getCorrectPartImage(List<DamAssetItem> items) {
    	DamAssetItem correctItem = new DamAssetItem();

        for (DamAssetItem item : items) {
            /*
             * DAM & OLE Image Requirements per TK
             * -----------------------------------
             * - deleted must equal false
             * - assetType must equal 4
             * 
             * Might need to add uploadDate latest logic like Machine if more than one image is returned.
             */           
        
            if (!item.isDeleted() && "4".equals(item.getAssetType())) {
                correctItem = item;                
                break;
            }            
        }
        return correctItem;
    }
    
    public ImagesVO searchMachineImages(String modelNumber) {
        LOG.info("Searching the DAM by modelNumber to get machine image urls");
        DamAssetSearchResponse damResponse = null;
        ResponseEntity<DamAssetSearchResponse> response = null;
        try
        {
    		JSONObject requestBody = new JSONObject();
    		requestBody.put("freeText", modelNumber + HERO);
    		requestBody.put("count", 1000);
    		requestBody.put("sAssetType", 4);
         
    		response = webClientV5.post()
    					.uri(searchUrlV5)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(false))
    					.body(Mono.just(requestBody.toString()), String.class)    					
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
    		return getMachineImagesResponse(modelNumber, damResponse);
        }
        catch(Exception ex)
        {
        	LOG.error("Search failed, attempt again with new access key.");
        	JSONObject requestBody = new JSONObject();
    		requestBody.put("freeText", modelNumber);
    		requestBody.put("count", 1000);
         
    		response = webClientV5.post()
    					.uri(searchUrlV5)
    					.header("Content-Type", "application/json")
    					.header("Authorization", "AccessKey "+this.getAccessKeyV5(true))
    					.body(Mono.just(requestBody.toString()), String.class)    					
    					.retrieve()
    					.toEntity(DamAssetSearchResponse.class)
    					.block();
    		damResponse = Objects.requireNonNull(response).getBody();
    		return getMachineImagesResponse(modelNumber, damResponse);
        }
    }

	// CLOUD-483: Only accept DAM items whose title exactly matches "{modelNumber}_HERO" (latest uploadDate wins).
	// Previously the first search result was used without a title check, returning another model's image
	// (e.g. 600AJ -> X600AJ). Returns "404" when no exact match exists.
	private ImagesVO getMachineImagesResponse(String modelNumber, DamAssetSearchResponse damResponse)
	{
		String latestImportDate = "";
		int index = -1; 
		int counter = 0;

		for (DamAssetItem item : damResponse.getItems())
		{
			boolean isExactMatch = StringUtils.isNotBlank(item.getTitle())
					&& item.getTitle().equals(modelNumber + HERO)
					&& StringUtils.isNotBlank(item.getThumbnailUrl());

			if (isExactMatch)
			{
				if (index == -1)
				{					
					index = counter;
					latestImportDate = item.getUploadDate();
				}
				else
				{
					String[] damDateSA = item.getUploadDate().split("\\.");
					String[] latestImportDateSA = latestImportDate.split("\\.");
					try
					{
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
						Date latestImportDateD = formatter.parse(latestImportDateSA[0]);
						Date currentImportDateD = formatter.parse(damDateSA[0]);

						if (latestImportDateD.before(currentImportDateD))
						{
							index = counter;
							latestImportDate = item.getUploadDate();
						}
					}
					catch (ParseException e)
					{
						e.printStackTrace();
						LOG.error("Error Parsing Import Date from DAM Item.", latestImportDateSA[0]);
					}
				}
			}
			counter++;
		}

		if (index == -1)
		{
			
			return new ImagesVO(modelNumber, "404", "404");
		}

		DamAssetItem latestItem = damResponse.getItems().get(index);
		String[] thumbnailSA = latestItem.getThumbnailUrl().split("\\?");
		String[] sourceUrlSA = latestItem.getSourceUrl().split("\\?");
		return new ImagesVO(modelNumber, thumbnailSA[0], sourceUrlSA[0]);
	}
    
    public String getMachineImagesURLFromFragment(String urlFragment)
    {
    	String staticAccessKey = "?accessKey="+this.getAccessKeyV5(false);
    	return urlFragment+staticAccessKey;
    }
    
    public String getMachineImagesURLFromFragmentNewKey(String urlFragment)
    {
    	String staticAccessKey = "?accessKey="+this.getAccessKeyV5(true);
    	return urlFragment+staticAccessKey;
    }
    
    private String getTreeNodeIdForDocumentType(String documentType)
    {
    	if (documentType.equals(DECAL)) 
    	{
    		return arSearchDocumentTypeDecalTreeNodeId;
    	} else if (documentType.equals(ACCESSORY)) {
    		return arSearchDocumentTypeAccessoryTreeNodeId;
    	} else if (documentType.equals(MACHINE)) {
    		return arSearchDocumentTypeMachineTreeNodeId;
    	}
    	else {
    		//default to Machine
    		return arSearchDocumentTypeMachineTreeNodeId;
    	}
    }
    
    private DamSearchArRequest buildSearchArRequest(String documentType, String productJLGItemTreeNodeId) {
    	List<DamSearchArFacetField> facetFields =  new ArrayList<DamSearchArFacetField>();
    	DamSearchArFacetField documentTypeFacet = new DamSearchArFacetField();
    	documentTypeFacet.setSearchKey(arSearchDocumentTypeGuid);
    	documentTypeFacet.setValues(new String[] {getTreeNodeIdForDocumentType(documentType)});
    	facetFields.add(documentTypeFacet);
    	
    	DamSearchArFacetField productJLGFacet = new DamSearchArFacetField();
    	productJLGFacet.setSearchKey(arSearchProductJLGGuid);
    	productJLGFacet.setValues(new String[] {productJLGItemTreeNodeId});
    	facetFields.add(productJLGFacet);

    	// For Decal and Machine, restrict results to the configured DAM asset category
    	if (DECAL.equals(documentType) || MACHINE.equals(documentType)) {
    		DamSearchArFacetField categoryFacet = new DamSearchArFacetField();
    		categoryFacet.setSearchKey(CATEGORY_SEARCH_KEY);
    		categoryFacet.setOperation("Or");
    		categoryFacet.setValues(arSearchDocumentTypeDecalCategory);
    		facetFields.add(categoryFacet);
    	}

    	return new DamSearchArRequest(facetFields);
    
    }

   private DamSearchManualMetadataRequest buildSearchManualMetadataRequest(boolean allManuals) {
        List<DamSearchManualMetadataFacetField> facetFields = new ArrayList<>();
        
        // Deleted facet
        DamSearchManualMetadataFacetField deletedFacet = new DamSearchManualMetadataFacetField();
        deletedFacet.setSearchKey("deleted");
        deletedFacet.setValues(new String[]{"false"});
        facetFields.add(deletedFacet);
        
        // Channel folder facet
        DamSearchManualMetadataFacetField channelFolderFacet = new DamSearchManualMetadataFacetField();
        channelFolderFacet.setSearchKey("channelFolder");
        channelFolderFacet.setValues(new String[]{"126"});
        channelFolderFacet.setRecursive(false);
        facetFields.add(channelFolderFacet);
        
        // Document type facet
        DamSearchManualMetadataFacetField docTypeFacet = new DamSearchManualMetadataFacetField();
        docTypeFacet.setSearchKey(manualSearchDocumentTypeGuid);
        docTypeFacet.setValues(new String[]{"1051"});
        docTypeFacet.setOperation("Or");
        facetFields.add(docTypeFacet);
        
        // Derived from facet
        DamSearchManualMetadataFacetField derivedFromFacet = new DamSearchManualMetadataFacetField();
        derivedFromFacet.setSearchKey("derivedFrom");
        derivedFromFacet.setMissingValueHandling("OnlyShowEmpty");
        facetFields.add(derivedFromFacet);
        

        DamSearchManualMetadataFacetField productJLGFacet = new DamSearchManualMetadataFacetField();
        productJLGFacet.setSearchKey(manualSearchManualLanguageGuid);
        productJLGFacet.setValues(new String[]{"2169"});
        productJLGFacet.setOperation("Or");
        facetFields.add(productJLGFacet);
        
        // Last changed date facet
        DamSearchManualMetadataFacetField lastChangedDateFacet = new DamSearchManualMetadataFacetField();
        lastChangedDateFacet.setSearchKey("lastChangedDate");

		LocalDateTime today = LocalDateTime.now().minusDays(1).withHour(23).withMinute(59).withSecond(59).withNano(999000000);
		LocalDateTime sevenDaysAgo = today.minusDays(6).withHour(0).withMinute(0).withSecond(0).withNano(0);
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");

		String fromDate = sevenDaysAgo.format(formatter);
		String toDate = today.format(formatter);
		DamSearchManualMetadataFacetField.DateRange dateRange = new DamSearchManualMetadataFacetField.DateRange(fromDate, toDate);

        //DamSearchManualMetadataFacetField.DateRange dateRange = new DamSearchManualMetadataFacetField.DateRange("2025-11-01T00:00:00.000", "2025-11-18T23:59:59.999");

	   if(!allManuals){
		   lastChangedDateFacet.setDateRange(dateRange);
	   }


        facetFields.add(lastChangedDateFacet);
        
        // Meta field item guids
        List<String> metaFieldItemGuids = new ArrayList<>();
        metaFieldItemGuids.add(manualSearchManualLanguageGuid);
        metaFieldItemGuids.add(manualSearchModelSeriesJLGGuid);
        metaFieldItemGuids.add(manualSearchPvcGuid);
        metaFieldItemGuids.add(manualSearchModelNumberJLGGuid);
        metaFieldItemGuids.add(manualSearchMarketingBrandGuid);
        metaFieldItemGuids.add(manualSearchSafetyApprovalNoteGuid);
        metaFieldItemGuids.add(manualSearchLegalApprovalNoteGuid);
        metaFieldItemGuids.add(manualSearchRevisionGuid);
        metaFieldItemGuids.add(manualSearchSafetySpecificationGuid);
        metaFieldItemGuids.add(manualSearchProductCodeGuid);
        metaFieldItemGuids.add(manualSearchManualTypeGuid);
        metaFieldItemGuids.add(manualSearchTechPubFileNameGuid);
        metaFieldItemGuids.add(manualSearchTechPubPartNumberGuid);
        metaFieldItemGuids.add(manualSearchModelTypeJLGGuid);
	   metaFieldItemGuids.add(manualSearchSerialNumberRangeStartGuid);
	   metaFieldItemGuids.add(manualSearchSerialNumberRangeEndGuid);
        
        // Sort by
        List<DamSearchManualMetadataRequest.SortBy> sortBy = new ArrayList<>();
        sortBy.add(new DamSearchManualMetadataRequest.SortBy("assetId", "Ascending"));
        
        // Format IDs
        List<Integer> formatIds = new ArrayList<>();
        formatIds.add(-1);
	   DamSearchManualMetadataRequest request = new DamSearchManualMetadataRequest(facetFields, metaFieldItemGuids, sortBy, formatIds);
	   if (allManuals) {
		   request.setCount(10000);
	   }
        return request;
    }
   
   private DamAccessTokenVO callGetAccessToken()
   {
	   JSONObject requestBody = new JSONObject();
		requestBody.put("Username", username);
		requestBody.put("Password", password);
		requestBody.put("PasswordEncoding", "Md5");
    
       String responseJSON = webClientV5.post()
       		.uri(getAccessKeyUrlV5)
       		.header("Content-Type", "application/json")
               .body(Mono.just(requestBody.toString()), String.class)
               .retrieve()
               .onStatus(
                       HttpStatus.BAD_REQUEST::equals,
               	    resp -> {
                           return resp.bodyToMono(String.class)
                                   .flatMap(errorBody -> {
                                       return Mono.error(new ServiceException(
               	                            new ErrorMessage(500, WholeGoodsConstants.APP_NAME, WholeGoodsConstants.DAM_SEARCH_SERVICE,
               	                            		"Get new Access Key failed.", "400", null)));
                                   });
                       }
               		)
               .bodyToMono(String.class)
               .block();
       JSONObject jsonObject = new JSONObject(responseJSON);
       String token = jsonObject.getString("token");
       //LOG.info("Got new Access Key : {}", token);
       // Set Access Key to in-memory storage
       //accessKeyCacheV5.putSecurityCacheV5(1L, token);
       return new DamAccessTokenVO(token);
   }
   
   /*
	 * This method is attempting to get a DAM Access Token from Redis.
	 */	
	public String getAccessKeyV5(boolean hasExpired) {
		LOG.info("START - Calling getDamAccessTokenFromRedis method.");
		StopWatch watch = new StopWatch();
	    watch.start();
	    
	    DamAccessTokenVO damAccessToken = new DamAccessTokenVO();
	    
	    if (useRedis)
		{
	    	if (!hasExpired) 
	    	{
		    	damAccessToken = redisTemplateDamAccessToken.opsForValue().get(WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS);	
				if (damAccessToken == null) 
				{
					//DAM Access Token was not found in Redis, call callGetAccessToken and update cache.
					damAccessToken = callGetAccessToken();
					LOG.info(String.format("Adding %s to Redis with redisTemplateDamAccessToken", WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS));
					redisTemplateDamAccessToken.opsForValue().set(WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS, damAccessToken, 1, TimeUnit.DAYS);
				}	
	    	}
	    	else 
	    	{
	    		//DAM Access Token has expired, get new one and update cache.
				damAccessToken = callGetAccessToken();
				LOG.info(String.format("Adding %s to Redis with redisTemplateDamAccessToken", WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS));
				redisTemplateDamAccessToken.opsForValue().set(WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS, damAccessToken, 1, TimeUnit.DAYS);
	    	}
		}
		else
		{
			damAccessToken = callGetAccessToken();
		}
		
		 watch.stop();
		 LOG.info(String.format("getDamAccessTokenFromRedis call lapse time (ms): %s", watch.getTime()));
		 return damAccessToken.getAccessToken();
	}
	
	public void resetAccessToken()
	{
		redisTemplateDamAccessToken.opsForValue().set(WholeGoodsConstants.DAM_ACCESS_TOKEN_REDIS, new DamAccessTokenVO("9B9400817D121024100F457E0A0AA9924683C25A1B97C9B844DCBF966B69"), 1, TimeUnit.DAYS);
	}
}
