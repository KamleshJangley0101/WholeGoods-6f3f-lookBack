package com.jlg.gateway.wholegoods.controller;

import java.io.IOException;
import java.util.List;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.gateway.wholegoods.dto.DamResponseDTO;
import com.jlg.gateway.wholegoods.service.DamService;
import com.jlg.gateway.wholegoods.service.RedisService;
import com.jlg.gateway.wholegoods.vo.ArSearchResponseVO;
import com.jlg.gateway.wholegoods.vo.DamCachePartImage;
import com.jlg.gateway.wholegoods.vo.ImagesVO;
import com.jlg.gateway.wholegoods.vo.MachineImagesRequestVO;
import com.jlg.gateway.wholegoods.vo.MachineImagesResponseVO;
import com.jlg.gateway.wholegoods.vo.DamJLGManualResponse;
import com.jlg.gateway.wholegoods.vo.ManualMetadataResponseWrapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
public class DamController {
	private static final Logger LOG = LoggerFactory.getLogger(DamController.class);
	private static final String NOT_FOUND = "404";

	@Value(value = "classpath:images/OLE_No_Image_Aftermarket_Jerrdan.jpg")
	private Resource jdNoImage;

	@Value(value = "classpath:images/OLE_No_Image_Aftermarket_JLG.jpg")
	private Resource jlgNoImage;

	private final DamService damService;
	private final RedisService redisService;
	
	public DamController(DamService damService, RedisService redisService) {
		this.damService = damService;
		this.redisService = redisService;
	}

	
	@RequestMapping(value = "/api/v1/arSearch", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<ArSearchResponseVO> damARSearch(@RequestParam(required = false) String documentType,
    																	 @RequestParam(required = false) String product,
    																	 @RequestParam(required = false) String name) {		
		LOG.info("Calling ARSearch - DAM v5");
		DamResponseDTO responseDTO = redisService.arSearchFromRedis(documentType, product);
		return new ResponseEntity<>(new ArSearchResponseVO(responseDTO.getImages(), responseDTO.getZips()), HttpStatus.OK);
    }	

	@RequestMapping(value="/api/v1/machineImages", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<MachineImagesResponseVO> getMachineImages(@Valid @RequestBody MachineImagesRequestVO modelNumbers) {
		
		LOG.info("Calling GetMachineImagesFromRedis - DAM v5");
		MachineImagesResponseVO responseDTO = redisService.getMachineImagesFromRedis(modelNumbers.getModelNumbers());
		return new ResponseEntity<>(responseDTO, HttpStatus.OK);		
	}
	
	/**
	 * New endpoint for getting a single machine image, similar to Get Part Image.
	 * @param model
	 * @return
	 * @throws IOException
	 */
	@RequestMapping(value = "/api/v1/machineImage/{model}", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
    public @ResponseBody byte[] getMachineImageByModel(@PathVariable("model") @NotBlank String model) throws IOException
    {
		LOG.info("Calling getMachineImageByModel - DAM v5 - with model: "+model);
		MachineImagesResponseVO responseDTO = redisService.getMachineImagesFromRedis(List.of(model));
		ImagesVO machineImage = responseDTO.getImages().get(0);		
		if (machineImage.getImageUrl().equals(NOT_FOUND))
		{
			return IOUtils.toByteArray(jlgNoImage.getInputStream());
		}
		else
		{
			try
			{				
				return damService.getMachineImageFromURLV5(machineImage.getImageUrl());
			}catch (Exception ex)
			{	
				//Need to call redisService to update expire to 14 days
				LOG.error("A URL was found for this model but failed when trying to access it. Reset expiration to 14 days. Model: "+ model);				
				return IOUtils.toByteArray(jlgNoImage.getInputStream());
			}
		}
    }		

	@RequestMapping(value = "/api/v1/partImage", method = RequestMethod.GET, produces = MediaType.IMAGE_JPEG_VALUE)
    public @ResponseBody byte[] getPartImageByPartNumber(@RequestParam("partNumber") @NotBlank String partNumber, @RequestParam("brand") @NotBlank String brand) throws IOException
    {
		LOG.info("Calling partImagesearch - DAM v5 - with partNumber: "+partNumber);
		DamCachePartImage partImage = redisService.getPartImageFromRedis(partNumber);
		if (partImage.isImageNotFound())
		{
			if (brand.equals("JD"))
			{
				return IOUtils.toByteArray(jdNoImage.getInputStream());
			}
			else
			{
				return IOUtils.toByteArray(jlgNoImage.getInputStream());
			}

		}
		else
		{
			try
			{
				//On rare occasions the URL returned from DAM is not found, this is to catch that.
				return damService.getPartImageFromURLV5(partImage);		
			}catch (Exception ex)
			{	
				//Need to call redisService to update expire to 14 days
				LOG.error("A URL was found for this partNumber but failed when trying to access it. Remove from Redis so it re-tries next time from the DAM. PartNumber: "+ partNumber);				
				redisService.removeFromRedisByPartNumber(partImage);
				if (brand.equals("JD"))
				{
					return IOUtils.toByteArray(jdNoImage.getInputStream());
				}
				else
				{
					return IOUtils.toByteArray(jlgNoImage.getInputStream());
				}
			}
		}
    }


	/**
	 * New endpoint to get weekly delta of manuals metadata.
	 * @return
	 */
	@Secured({WholeGoodsConstants.WHOLEGOODS_AQUANTAPI_GROUP_ROLE, WholeGoodsConstants.WHOLEGOODS_MANUALS_GROUP_ROLE})
	@RequestMapping(value="/api/v1/manuals/metadata", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody ResponseEntity<ManualMetadataResponseWrapper> getManualsMetadata() {
        LOG.info("Calling getManualsMetadata");
        List<DamJLGManualResponse> response = damService.searchManualMetadata(false);
		ManualMetadataResponseWrapper wrapper = new ManualMetadataResponseWrapper(response);
        return new ResponseEntity<>(wrapper, HttpStatus.OK);
    }

	@Secured({WholeGoodsConstants.WHOLEGOODS_AQUANTAPI_GROUP_ROLE, WholeGoodsConstants.WHOLEGOODS_MANUALS_GROUP_ROLE})
	@RequestMapping(value="/api/v1/manuals/allmetadata", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public @ResponseBody ResponseEntity<ManualMetadataResponseWrapper> getAllManualsMetadata() {
		LOG.info("Calling getAllManualsMetadata");
		List<DamJLGManualResponse> response = damService.searchManualMetadata(true);
		ManualMetadataResponseWrapper wrapper = new ManualMetadataResponseWrapper(response);
		return new ResponseEntity<>(wrapper, HttpStatus.OK);
	}
}