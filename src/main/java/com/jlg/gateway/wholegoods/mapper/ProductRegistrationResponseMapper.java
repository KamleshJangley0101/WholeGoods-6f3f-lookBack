package com.jlg.gateway.wholegoods.mapper;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegCreateResponse;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegException;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegMessage;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegResponse;
import com.jlg.gateway.wholegoods.dto.productRegistration.ProductRegistrationResponseDTO;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.vo.ProductRegistrationResponseVO;

/**
 * Maps the raw System-Link (ION) product registration JSON response into a clean
 * {@link ProductRegistrationResponseVO}. Follows the same error-handling philosophy as
 * {@link PicklistResponseMapper} - throws a {@link ServiceException} when ION reports a failure.
 * On success it returns a VO with {@code success = true}.
 */
@Service
public class ProductRegistrationResponseMapper implements Mapper<String, ProductRegistrationResponseVO> {

    private static final Logger LOG = LoggerFactory.getLogger(ProductRegistrationResponseMapper.class);
    private static final String SERVICE_NAME = "ION_PRODUCT_REGISTRATION_SERVICE";

    private final ObjectMapper objectMapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY, true);

    @Override
    public ProductRegistrationResponseVO map(String input) {
        ProductRegistrationResponseDTO dto = deserialize(input);

        if (dto == null || dto.getSystemLink() == null || dto.getSystemLink().getResponse() == null) {
            throw new ServiceException(new ErrorMessage(500, "ION", SERVICE_NAME,
                    "ION returned an empty or invalid product registration response",
                    "Service failed to process the request. ION returned an invalid response.", null));
        }

        ProductRegResponse ionResponse = dto.getSystemLink().getResponse();
        ProductRegCreateResponse createResponse = ionResponse.getCreateResponse();

        boolean actionSucceeded = createResponse != null
                && Boolean.TRUE.equals(createResponse.getActionSucceeded());
        boolean hasErrors = Boolean.TRUE.equals(ionResponse.getHasErrors());
        boolean success = actionSucceeded && !hasErrors;

        if (!success) {
            String errorDetail = buildErrorDetail(createResponse);
            LOG.error("ION product registration failed. Detail : {}", errorDetail);
            throw new ServiceException(new ErrorMessage(500, "ION", SERVICE_NAME,
                    "ION returned error response for product registration",
                    StringUtils.isBlank(errorDetail)
                            ? "Service failed to process the request. ION returned error response."
                            : errorDetail,
                    null));
        }

        ProductRegistrationResponseVO response = new ProductRegistrationResponseVO();
        response.setSuccess(true);
        return response;
    }

    private ProductRegistrationResponseDTO deserialize(String input) {
        if (StringUtils.isBlank(input)) {
            throw new ServiceException(new ErrorMessage(500, "ION", SERVICE_NAME,
                    "ION returned an empty product registration response",
                    "Service failed to process the request. ION returned an empty response.", null));
        }
        try {
            return objectMapper.readValue(input, ProductRegistrationResponseDTO.class);
        } catch (Exception e) {
            LOG.error("Failed to deserialize ION product registration response. Error : {}", e.getMessage());
            throw new ServiceException(new ErrorMessage(500, "ION", SERVICE_NAME,
                    "Failed to parse ION product registration response", e.getMessage(), null));
        }
    }

    private String buildErrorDetail(ProductRegCreateResponse createResponse) {
        if (createResponse == null || createResponse.getException() == null) {
            return "";
        }
        ProductRegException exception = createResponse.getException();
        if (exception.getMessages() == null) {
            return exception.getText() == null ? "" : exception.getText();
        }
        List<String> texts = new ArrayList<>();
        for (ProductRegMessage message : exception.getMessages()) {
            if (StringUtils.isNotBlank(message.getText())) {
                texts.add(message.getText());
            }
        }
        return StringUtils.join(texts, " | ");
    }
}
