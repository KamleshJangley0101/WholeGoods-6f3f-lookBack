/**
	 *
	 * @api {GET} https://apis-d.jlg.com/wholegoods/api/v2/partImage?sku={sku}&owner={owner}&uom={uom} Part Image Search
	 * @apiVersion 1.0.0
	 * @apiName Parts Image Search Service
	 * @apiGroup DAM
	 *
	 * @apiDescription This Service is used by the WMS team to retrieve a byte array of a part image based on their specific requirements. All other clients, should use v1 of this service.
	 *
	 * @apiParam [partNumber] The part number, which is only required if sku is NOT passed in. If partNumber and sku are passed in, partNumber will be used.
	 * @apiParam {String="JD","JLG"} [brand] The brand of the site requesting the parts image either Jerr-Dan (JD) or JLG. This is only required if owner is NOT passed in. 
	 * @apiParam {String="JD","JLG"} [owner] The brand of the site requesting the parts image either Jerr-Dan (JD) or JLG. This is only required if brand is NOT passed in.
	 * @apiParam [sku] The sku number, which is only required if partNumber is NOT passed in.
	 * @apiParam [uom] The unit of measure.
	 *
	 * @apiSuccessExample Success-Response:
	 * 	HTTP/1.1 200 OK
	 *  The byte array is returned with a MediaType of JPG.
	 *
	 * @apiError BadRequestException Occurs when request data validation fails
	 * @apiError ServiceException Occurs when user service is down
	 *
	 * @apiErrorExample BadRequestException:
	 *  HTTP/1.1 400 Bad Request
	 *  "httpStatus": 400,
	    "system": "GATEWAY_WHOLEGOODS",
	    "developerMessage": "Request Validation Failed",
	    "errors": [
	        {
	            "field": "partNumber",
	            "description": "partNumber cannot be null"
	        }
	    ]
	 *
	 ** @apiErrorExample ServiceException:
	 * HTTP/1.1 500 Internal Server Error
	 *{
	    "httpStatus": 500,
	    "system": "GATEWAY_WHOLEGOODS",
	    "errors": [
	        {
	            "field": null,
	            "description": "Service is down"
	        }
	    ]
	  }
	 */