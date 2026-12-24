package com.jlg.gateway.wholegoods.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.configuration.TechManualsProperties;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadAcceptedResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadRequestDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.CustomerType;
import com.jlg.gateway.wholegoods.dto.techmanuals.TechManualSearchMachineDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.TechManualSearchRequestDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.UpdatedTechManualsResponseDTO;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorCode;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.service.techmanuals.TechManualsService;
import com.jlg.gateway.wholegoods.util.LogSanitizer;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class TechManualsController {

	private static final Logger LOG = LoggerFactory.getLogger(TechManualsController.class);
	private static final String HEADER_CUSTOMER_TYPE = "X-Customer-Type";
	private static final String HEADER_CUSTOMER_NUMBER = "X-Customer-Number";
	private static final String TRACE_ID_KEY = "jlg-trace-id";

	private final TechManualsService techManualsService;
	private final TechManualsProperties techManualsProperties;

	/**
	 * Tech manuals changed in the lookback window (default 3 days, today excluded) for JLG, Hinowa and Jerr-Dan,
	 * filtered by customer type.
	 * <ul>
	 * <li>X-Customer-Type: required. Must be Traditional or Retail (case-insensitive), else 400.</li>
	 * <li>X-Customer-Number: required.</li>
	 * <li>lookBack: optional query param (1 to maxLookbackDays, default 14). Overrides the default lookback window.</li>
	 * </ul>
	 */
	@Secured({WholeGoodsConstants.APIM_ROLE})
	@GetMapping(value = "/api/v1/tech-manuals/updated", produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UpdatedTechManualsResponseDTO> getUpdatedTechManuals(
			@RequestHeader(value = HEADER_CUSTOMER_TYPE, required = false) String customerType,
			@RequestHeader(value = HEADER_CUSTOMER_NUMBER, required = false) String customerNumber,
			@RequestParam(value = "lookBack", required = false) Integer lookBack) {

		LOG.info("Calling getUpdatedTechManuals - customerType: {}, customerNumber: {}, lookBack: {}",
				LogSanitizer.sanitize(customerType), LogSanitizer.sanitize(customerNumber), lookBack);

		CustomerType type = validateCustomerHeaders(customerType, customerNumber);
		validateLookBack(lookBack);

		UpdatedTechManualsResponseDTO response = techManualsService.getUpdatedTechManuals(type,
				customerNumber.trim(), lookBack);
		LOG.info("Completed getUpdatedTechManuals - customerType: {}, customerNumber: {}, manuals: {}", type,
				LogSanitizer.sanitize(customerNumber), response.getData().size());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	/**
	 * One-time load of the tech manuals for a customer's machines. Responds immediately; the oleapis calls run
	 * in the background and the result is emailed to emailAddress. How often it may be called is limited at APIM.
	 * <ul>
	 * <li>200: the load has started</li>
	 * <li>400: customerNumber, customerType or emailAddress missing or invalid, machines empty, or too many
	 * machines. A machine missing a field does not reject the request: it goes to the failed file.</li>
	 * </ul>
	 */
	@Secured({WholeGoodsConstants.APIM_GROUP_ROLE})
	@PostMapping(value = "/api/v1/tech-manuals/bulk-load", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<BulkLoadAcceptedResponseDTO> bulkLoad(@Valid @RequestBody BulkLoadRequestDTO request) {
		int totalMachines = request.getMachines().size();
		int batchSize = Math.max(1, techManualsProperties.getBulkLoad().getBatchSize());
		String traceId = MDC.get(TRACE_ID_KEY);
		LOG.info("[TechManuals][BulkLoad][customer={}][type={}][traceId={}] Calling bulkLoad - totalMachines: {}, totalCalls: {}, emailAddress: {}",
				LogSanitizer.sanitize(request.getCustomerNumber()), LogSanitizer.sanitize(request.getCustomerType()),
				traceId, totalMachines, (totalMachines + batchSize - 1) / batchSize,
				LogSanitizer.sanitize(request.getEmailAddress()));

		Optional<CustomerType> type = CustomerType.fromHeader(request.getCustomerType());
		if (type.isEmpty()) {
			String message = "Invalid customerType '" + request.getCustomerType()
					+ "'. Allowed values: Traditional, Retail";
			List<ErrorCode> errors = new ArrayList<>();
			errors.add(new ErrorCode("customerType", "Allowed values: Traditional, Retail"));
			throw badRequest(message, errors);
		}

		int maxMachines = techManualsProperties.getBulkLoad().getMaxMachines();
		if (totalMachines > maxMachines) {
			String message = "Too many machines: " + totalMachines + ". At most " + maxMachines
					+ " machines are allowed per request";
			List<ErrorCode> errors = new ArrayList<>();
			errors.add(new ErrorCode("machines", "At most " + maxMachines + " machines are allowed"));
			throw badRequest(message, errors);
		}

		BulkLoadAcceptedResponseDTO response = techManualsService.acceptBulkLoad(request, type.get());
		LOG.info("[TechManuals][BulkLoad][customer={}][type={}][traceId={}] Bulk load accepted - totalMachines: {}, validMachines: {}, invalidMachines: {}, totalCalls: {}",
				LogSanitizer.sanitize(request.getCustomerNumber()), LogSanitizer.sanitize(request.getCustomerType()),
				response.getTraceId(), response.getTotalMachines(), response.getValidMachines(), response.getInvalidMachines(),
				response.getTotalCalls());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	/**
	 * <ul>
	 * <li>X-Customer-Number: required.</li>
	 * <li>X-Customer-Type: required. Must be Traditional or Retail (case-insensitive), else 400.</li>
	 * <li>400: missing X-Customer-Number or X-Customer-Type, invalid X-Customer-Type, machines empty or too many, a machine missing
	 * serialNumber, pvcCode, productCode or modelNumber, or oleapis rejected the request.</li>
	 * <li>502: oleapis failed or did not respond.</li>
	 * </ul>
	 */
	@Secured({WholeGoodsConstants.APIM_ROLE})
	@PostMapping(value = "/api/v1/tech-manuals/search", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<OleTechPubResponseDTO> search(
			@RequestHeader(value = HEADER_CUSTOMER_NUMBER, required = false) String customerNumber,
			@RequestHeader(value = HEADER_CUSTOMER_TYPE, required = false) String customerType,
			@Valid @RequestBody TechManualSearchRequestDTO request) {
		List<TechManualSearchMachineDTO> machines = request.getMachines();
		LOG.info("[TechManuals][Search][customer={}][type={}] Calling search - machines: {}",
				LogSanitizer.sanitize(customerNumber), LogSanitizer.sanitize(customerType), machines.size());

		CustomerType type = validateCustomerHeaders(customerType, customerNumber);

		int maxMachines = techManualsProperties.getSearch().getMaxMachines();
		if (machines.size() > maxMachines) {
			String message = "Too many machines: " + machines.size() + ". At most " + maxMachines
					+ " machines are allowed per request";
			List<ErrorCode> errors = new ArrayList<>();
			errors.add(new ErrorCode("machines", "At most " + maxMachines + " machines are allowed"));
			throw badRequest(message, errors);
		}

		OleTechPubResponseDTO response = techManualsService.searchTechManuals(machines, customerNumber.trim(),
				type);
		LOG.info("[TechManuals][Search][customer={}] Completed search - machines: {}, mapping: {}, techPubs: {}",
				LogSanitizer.sanitize(customerNumber), machines.size(), response.getMapping().size(),
				response.getTechPubs().size());
		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	/**
	 * X-Customer-Type and X-Customer-Number are both required: a missing or blank header is a 400 that lists every
	 * missing header. X-Customer-Type must be Traditional or Retail (case-insensitive), else 400.
	 */
	private CustomerType validateCustomerHeaders(String customerType, String customerNumber) {
		List<String> missing = new ArrayList<>();
		List<ErrorCode> errors = new ArrayList<>();
		if (StringUtils.isBlank(customerType)) {
			missing.add(HEADER_CUSTOMER_TYPE);
			errors.add(new ErrorCode(HEADER_CUSTOMER_TYPE, "Required header is missing"));
		}
		if (StringUtils.isBlank(customerNumber)) {
			missing.add(HEADER_CUSTOMER_NUMBER);
			errors.add(new ErrorCode(HEADER_CUSTOMER_NUMBER, "Required header is missing"));
		}
		if (!missing.isEmpty()) {
			String message = "Missing required header(s): " + String.join(", ", missing);
			throw badRequest(message, errors);
		}

		Optional<CustomerType> type = CustomerType.fromHeader(customerType);
		if (type.isEmpty()) {
			String message = "Invalid " + HEADER_CUSTOMER_TYPE + " '" + customerType
					+ "'. Allowed values: Traditional, Retail";
			errors.add(new ErrorCode(HEADER_CUSTOMER_TYPE, "Allowed values: Traditional, Retail"));
			throw badRequest(message, errors);
		}
		return type.get();
	}

	private void validateLookBack(Integer lookBack) {
		if (lookBack == null) {
			return;
		}
		int maxLookbackDays = techManualsProperties.getDam().getMaxLookbackDays();
		if (lookBack < 1 || lookBack > maxLookbackDays) {
			String message = "Invalid lookBack '" + lookBack + "'. Allowed range: 1 to " + maxLookbackDays;
			List<ErrorCode> errors = new ArrayList<>();
			errors.add(new ErrorCode("lookBack", "Allowed range: 1 to " + maxLookbackDays));
			throw badRequest(message, errors);
		}
	}

	private BadRequestException badRequest(String message, List<ErrorCode> errors) {
		LOG.warn("TechManuals bad request: {}", LogSanitizer.sanitize(message));
		return new BadRequestException(new ErrorMessage(HttpStatus.BAD_REQUEST.value(), WholeGoodsConstants.APP_NAME,
				WholeGoodsConstants.TECH_MANUALS_SERVICE, message, message, errors), message);
	}
}
