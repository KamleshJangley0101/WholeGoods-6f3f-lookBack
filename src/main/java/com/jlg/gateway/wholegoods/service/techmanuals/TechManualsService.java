package com.jlg.gateway.wholegoods.service.techmanuals;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.ssl.SSLException;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jlg.gateway.wholegoods.WholeGoodsConstants;
import com.jlg.gateway.wholegoods.configuration.TechManualsProperties;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadAcceptedResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadJobInfo;
import com.jlg.gateway.wholegoods.dto.techmanuals.BulkLoadRequestDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.CustomerType;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubItem;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubMetaField;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubMetaOption;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubSearchRequest;
import com.jlg.gateway.wholegoods.dto.techmanuals.DamTechPubSearchResponse;
import com.jlg.gateway.wholegoods.dto.techmanuals.MachineDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubRequestDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.OleTechPubResponseDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.TechManualSearchMachineDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.UpdatedTechManualDTO;
import com.jlg.gateway.wholegoods.dto.techmanuals.UpdatedTechManualsResponseDTO;
import com.jlg.gateway.wholegoods.exception.BadRequestException;
import com.jlg.gateway.wholegoods.exception.ErrorCode;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.mapper.techmanuals.DamTechPubMapper;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import com.jlg.gateway.wholegoods.service.DamService;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient.OleCallException;
import com.jlg.gateway.wholegoods.service.clients.OracleServiceClient.OleCallResult;
import com.jlg.gateway.wholegoods.service.techmanuals.ManualSerialNumberRepository.ManualBrandRef;
import com.jlg.gateway.wholegoods.util.LogSanitizer;

/**
 * POST /api/v1/tech-manuals/bulk-load: see {@link #acceptBulkLoad}; the job itself runs in BulkLoadJobRunner.
 *
 * GET /api/v1/tech-manuals/updated:
 *  1. one DAM search per brand, run in parallel, paginated, each page retried up to max-attempts
 *  2. once all DAM calls finish, merge, de-duplicate, map
 *  3. special serial number lookup for AUSA / HINOWA manuals (Azure SQL stored procedure)
 *  4. isNew / isUpdated / isMetaUpdated evaluation
 */
@Service
public class TechManualsService {

	private static final Logger LOG = LoggerFactory.getLogger(TechManualsService.class);
	private static final DateTimeFormatter DAM_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS");
	private static final String OPERATION_OR = "Or";
	private static final String SORT_BY_KEY = "assetId";
	private static final String SORT_ORDER = "Ascending";
	private static final String TRACE_ID_KEY = "jlg-trace-id";

	/** manualCode labels whose manuals need a special serial number, and the Brand value sent to the stored procedure. */
	private static final String MANUAL_CODE_AUSA = "AUSA";
	private static final String MANUAL_CODE_HINOWA = "HINOWA";
	private static final String SP_BRAND_AUSA = "Ausa";
	private static final String SP_BRAND_HINOWA = "Hinowa";

	private final TechManualsProperties properties;
	private final DamService damService;
	private final ManualSerialNumberRepository manualSerialNumberRepository;
	private final DamTechPubMapper mapper;
	private final ExecutorService damExecutor;
	private final WebClient webClientV5;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Value("${dams.service.search.v5}")
	private String searchUrlV5;

	private final BulkLoadJobRunner bulkLoadJobRunner;
	private final OracleServiceClient oracleServiceClient;

	public TechManualsService(TechManualsProperties properties, DamService damService,
			ManualSerialNumberRepository manualSerialNumberRepository, DamTechPubMapper mapper,
			@Qualifier("techManualsDamExecutor") ExecutorService damExecutor, WebClientFactory webClientFactory,
			BulkLoadJobRunner bulkLoadJobRunner, OracleServiceClient oracleServiceClient)
			throws SSLException {
		this.properties = properties;
		this.damService = damService;
		this.manualSerialNumberRepository = manualSerialNumberRepository;
		this.mapper = mapper;
		this.damExecutor = damExecutor;
		this.webClientV5 = webClientFactory.createDamV5WebClient();
		this.bulkLoadJobRunner = bulkLoadJobRunner;
		this.oracleServiceClient = oracleServiceClient;
	}

	/** Customer type value oleapis expects. */
	private static String downstreamCustomerType(CustomerType customerType) {
		return customerType == CustomerType.TRADITIONAL ? "Traditional" : "Retail";
	}

	// ------------------------------------------------------------------- search

	/**
	 * POST /api/v1/tech-manuals/search
	 * @param customerType from X-Customer-Type, already validated by the controller
	 * @return the oleapis response (mapping + techPubs)
	 * @throws BadRequestException 400 when oleapis rejects the request (400);
	 *         502 for any other oleapis failure (error status, timeout, no response)
	 */
	public OleTechPubResponseDTO searchTechManuals(List<TechManualSearchMachineDTO> searchMachines,
			String customerNumber, CustomerType customerType) {
		// oleapis takes the shared MachineDTO; the fields are copied as received
		List<MachineDTO> machines = searchMachines.stream().map(TechManualSearchMachineDTO::toMachineDTO).toList();
		String safeCustomer = LogSanitizer.sanitize(customerNumber);

		String downstreamType = downstreamCustomerType(customerType);
		String prefix = String.format("[TechManuals][Search][customer=%s][type=%s]", safeCustomer, downstreamType);

		long start = System.currentTimeMillis();
		try {
			OleCallResult result = oracleServiceClient
					.getTechPubMappings(new OleTechPubRequestDTO(machines, downstreamType));
			OleTechPubResponseDTO body = result.body() != null ? result.body() : new OleTechPubResponseDTO();
			int rows = body.getMapping().size();
			LOG.info("{} oleapis responseCode={} elapsedMs={} machinesSent={} rowsReturned={} techPubs={}", prefix,
					result.status(), System.currentTimeMillis() - start, machines.size(), rows,
					body.getTechPubs().size());
			if (rows != machines.size()) {
				LOG.warn("{} rows returned ({}) differ from machines sent ({})", prefix, rows, machines.size());
			}
			return body;
		} catch (OleCallException ex) {
			long elapsedMs = System.currentTimeMillis() - start;
			LOG.warn("{} oleapis call failed: responseCode={} elapsedMs={} error={}", prefix,
					ex.getStatus() == 0 ? "none" : ex.getStatus(), elapsedMs, ex.getMessage(), ex);
			if (ex.getStatus() == HttpStatus.BAD_REQUEST.value()) {
				throw techManualsError(HttpStatus.BAD_REQUEST, "The tech pubs service rejected the request.",
						"oleapis returned HTTP 400");
			}
			throw techManualsError(HttpStatus.BAD_GATEWAY, "Tech pubs service unavailable, retry later.",
					ex.getStatus() == 0 ? "oleapis did not respond" : "oleapis returned HTTP " + ex.getStatus());
		}
	}

	// ---------------------------------------------------------------- bulk load

	/**
	 * POST /api/v1/tech-manuals/bulk-load: starts the job in the background.
	 *
	 * @return the 200 response (the job has started)
	 * @throws BadRequestException with status 503 when the job cannot be started (for example the pod is shutting down)
	 */
	public BulkLoadAcceptedResponseDTO acceptBulkLoad(BulkLoadRequestDTO request, CustomerType customerType) {
		TechManualsProperties.BulkLoad config = properties.getBulkLoad();
		String traceId = StringUtils.defaultIfBlank(MDC.get(TRACE_ID_KEY), UUID.randomUUID().toString());		
		String customerNumber = LogSanitizer.sanitize(request.getCustomerNumber().trim());
		String downstreamCustomerType = downstreamCustomerType(customerType);
		List<MachineDTO> machines = request.getMachines();
		int totalMachines = machines.size();
		String prefix = String.format("[TechManuals][BulkLoad][customer=%s][type=%s][traceId=%s]", customerNumber,
				downstreamCustomerType, traceId);

		// Machines missing any of the four fields (or null entries) are not sent to oleapis: they go to the
		// failed file. Order is kept in both lists.
		List<MachineDTO> validMachines = new ArrayList<>();
		List<MachineDTO> invalidMachines = new ArrayList<>();
		for (MachineDTO machine : machines) {
			if (machine == null) {
				// A null entry is treated as a machine with all four fields empty
				machine = new MachineDTO();
			}
			if (isComplete(machine)) {
				validMachines.add(machine);
			} else {
				invalidMachines.add(machine);
			}
		}
		int batchSize = Math.max(1, config.getBatchSize());
		int totalCalls = (validMachines.size() + batchSize - 1) / batchSize;

		String startedAt = Instant.now().toString();
		BulkLoadJobInfo info = new BulkLoadJobInfo(traceId, startedAt, customerNumber, downstreamCustomerType,
				request.getEmailAddress());

		try {
			bulkLoadJobRunner.start(validMachines, invalidMachines, downstreamCustomerType, info);
		} catch (TaskRejectedException ex) {
			LOG.error("{} Job could not be started: {}", prefix, ex.getMessage());
			throw bulkLoadError(HttpStatus.SERVICE_UNAVAILABLE, "Bulk load is unavailable, retry later.");
		}
		LOG.info("{} Job started: totalMachines={}, validMachines={}, invalidMachines={}, totalCalls={}", prefix,
				totalMachines, validMachines.size(), invalidMachines.size(), totalCalls);

		String message = "Bulk load started for " + validMachines.size() + " of " + totalMachines + " machines"
				+ (invalidMachines.isEmpty() ? ""
						: " (" + invalidMachines.size()
								+ " with a missing serialNumber, pvcCode, modelNumber or productCode will be in the failed file)")
				+ ", results will be emailed to " + request.getEmailAddress() + " once the process finishes.";
		return new BulkLoadAcceptedResponseDTO(message, traceId, totalMachines, validMachines.size(),
				invalidMachines.size(), totalCalls);
	}

	/** A machine is sent to oleapis only when all four fields have a non-blank value. */
	private static boolean isComplete(MachineDTO machine) {
		return StringUtils.isNotBlank(machine.getSerialNumber()) && StringUtils.isNotBlank(machine.getPvcCode())
				&& StringUtils.isNotBlank(machine.getModelNumber()) && StringUtils.isNotBlank(machine.getProductCode());
	}

	private BadRequestException bulkLoadError(HttpStatus status, String message) {
		return techManualsError(status, message, message);
	}

	/** An error response with the given status (GlobalExceptionHandler returns the status the ErrorMessage holds). */
	private static BadRequestException techManualsError(HttpStatus status, String message, String developerMessage) {
		List<ErrorCode> errors = new ArrayList<>();
		errors.add(new ErrorCode(null, message));
		return new BadRequestException(new ErrorMessage(status.value(), WholeGoodsConstants.APP_NAME,
				WholeGoodsConstants.TECH_MANUALS_SERVICE, message, developerMessage, errors), message);
	}

	public UpdatedTechManualsResponseDTO getUpdatedTechManuals(CustomerType customerType, String customerNumber) {
		return getUpdatedTechManuals(customerType, customerNumber, null);
	}

	public UpdatedTechManualsResponseDTO getUpdatedTechManuals(CustomerType customerType, String customerNumber,
			Integer lookBack) {
		StopWatch watch = new StopWatch();
		watch.start();
		TechManualsProperties.Dam dam = properties.getDam();

		// 1. Date window (default lookbackDays, today excluded)
		int lookbackDays = (lookBack != null) ? lookBack : dam.getLookbackDays();
		LocalDate today = LocalDate.now();
		LocalDate fromDate = today.minusDays(lookbackDays);
		LocalDate toDate = today.minusDays(1);
		LocalDateTime from = fromDate.atStartOfDay();
		LocalDateTime to = toDate.atTime(23, 59, 59, 999_000_000);
		LOG.info("[TechManuals][customer={}][type={}] Date window {} to {}", customerNumber, customerType,
				from.format(DAM_DATE_FORMAT), to.format(DAM_DATE_FORMAT));

		// 2. One request per brand
		Map<DamQuery, DamTechPubSearchRequest> requests = new LinkedHashMap<>();
		for (Map.Entry<String, TechManualsProperties.Brand> entry : dam.getBrands().entrySet()) {
			String brand = entry.getKey().toUpperCase();
			requests.put(new DamQuery(brand, false),
					buildRequest(entry.getValue(), customerType, from, to, false));
			if (isHinowaBrand(brand)) {
				requests.put(new DamQuery(brand, true),
						buildRequest(entry.getValue(), customerType, from, to, true));
			}
		}

		// 3. Access key fetched once, shared by all threads; refreshed on 401
		AtomicReference<String> token = new AtomicReference<>(damService.getAccessKeyV5(false));

		// 4. DAM calls in parallel
		Map<DamQuery, CompletableFuture<List<DamTechPubItem>>> futures = new LinkedHashMap<>();
		for (Map.Entry<DamQuery, DamTechPubSearchRequest> entry : requests.entrySet()) {
			DamQuery query = entry.getKey();
			DamTechPubSearchRequest request = entry.getValue();
			futures.put(query, CompletableFuture.supplyAsync(
					() -> fetchAllPages(query.label(), request, token, customerNumber), damExecutor));
		}

		// 5. Wait for ALL calls to finish (successful or not) before doing anything else
		CompletableFuture.allOf(futures.values().toArray(new CompletableFuture[0]))
				.handle((result, ex) -> null)
				.join();

		Map<DamQuery, List<DamTechPubItem>> itemsByBrand = new LinkedHashMap<>();
		List<String> failedBrands = new ArrayList<>();
		for (Map.Entry<DamQuery, CompletableFuture<List<DamTechPubItem>>> entry : futures.entrySet()) {
			try {
				itemsByBrand.put(entry.getKey(), entry.getValue().join());
			} catch (CompletionException ex) {
				Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
				LOG.error("[TechManuals][customer={}][brand={}] DAM call failed: {}", customerNumber,
						entry.getKey().label(), cause.getMessage(), cause);
				failedBrands.add(entry.getKey().label());
			}
		}
		if (!failedBrands.isEmpty()) {
			throw serviceException("Failed to retrieve updated tech manuals from DAM for brand(s): "
					+ String.join(", ", failedBrands));
		}

		// 6. Merge (brand order) and de-duplicate by assetId, keeping the first.
		// Existing brand requests keep their DAM-side audience filtering unchanged. Only the
		// separate Hinowa blank-audience branch is validated locally; both Hinowa calls retain
		// Hinowa provenance so blank manual codes can be defaulted before serial enrichment.
		Map<Object, DamTechPubItem> unique = new LinkedHashMap<>();
		Set<Long> hinowaAssetIds = new LinkedHashSet<>();
		IdentityHashMap<DamTechPubItem, Boolean> hinowaItems = new IdentityHashMap<>();
		int totalItems = 0;
		for (Map.Entry<DamQuery, List<DamTechPubItem>> entry : itemsByBrand.entrySet()) {
			DamQuery query = entry.getKey();
			boolean hinowaBranch = isHinowaBrand(query.brand());
			List<DamTechPubItem> eligibleItems = new ArrayList<>();
			for (DamTechPubItem item : entry.getValue()) {
				boolean eligible = !query.blankAudience() || isBlankAudienceMetadata(item);
				if (!eligible) {
					continue;
				}
				eligibleItems.add(item);
				if (hinowaBranch) {
					hinowaItems.put(item, Boolean.TRUE);
					if (item.getAssetId() != null) {
						hinowaAssetIds.add(item.getAssetId());
					}
				}
			}
			LOG.info("[TechManuals][customer={}][brand={}] {} eligible item(s) from DAM", customerNumber,
					query.label(), eligibleItems.size());
			for (DamTechPubItem item : eligibleItems) {
				totalItems++;
				Object key = item.getAssetId() != null ? item.getAssetId() : new Object();
				unique.putIfAbsent(key, item);
			}
		}

		// 7. Map
		List<UpdatedTechManualDTO> manuals = new ArrayList<>();
		Map<UpdatedTechManualDTO, String> uploadDates = new LinkedHashMap<>();
		Map<UpdatedTechManualDTO, Long> assetIds = new LinkedHashMap<>();
		for (DamTechPubItem item : unique.values()) {
			try {
				boolean confirmedHinowa = hinowaItems.containsKey(item)
						|| (item.getAssetId() != null && hinowaAssetIds.contains(item.getAssetId()));
				UpdatedTechManualDTO dto = mapper.toDto(item, confirmedHinowa);
				manuals.add(dto);
				uploadDates.put(dto, item.getUploadDate());
				assetIds.put(dto, item.getAssetId());
			} catch (Exception ex) {
				LOG.error("[TechManuals] Error mapping DAM asset {}, skipping it", item.getAssetId(), ex);
			}
		}

		// 8. Special serial numbers for AUSA / HINOWA manuals
		int specialSerialMatches = applySpecialSerialNumbers(manuals, customerNumber);

		// 9. Flags
		for (UpdatedTechManualDTO dto : manuals) {
			evaluateFlags(dto, uploadDates.get(dto), assetIds.get(dto), fromDate, toDate);
		}

		watch.stop();
		LOG.info("[TechManuals][customer={}][type={}] Completed: {} item(s) from DAM, {} after de-duplication, "
				+ "{} special serial number(s) matched, elapsed {} ms", customerNumber, customerType, totalItems,
				manuals.size(), specialSerialMatches, watch.getTime());
		return new UpdatedTechManualsResponseDTO(manuals);
	}

	// ------------------------------------------------------------------ request

	private DamTechPubSearchRequest buildRequest(TechManualsProperties.Brand brand, CustomerType customerType,
			LocalDateTime from, LocalDateTime to, boolean blankAudience) {
		TechManualsProperties.Dam dam = properties.getDam();
		List<DamTechPubSearchRequest.FacetField> facets = new ArrayList<>();

		// Base facets
		facets.add(new DamTechPubSearchRequest.FacetField("deleted", List.of("false")));

		DamTechPubSearchRequest.FacetField language = new DamTechPubSearchRequest.FacetField(
				dam.getLanguage().getGuid(), List.of(dam.getLanguage().getValue()));
		language.setOperation(OPERATION_OR);
		facets.add(language);

		DamTechPubSearchRequest.FacetField lastChanged = new DamTechPubSearchRequest.FacetField();
		lastChanged.setSearchKey("lastChangedDate");
		lastChanged.setDateRange(new DamTechPubSearchRequest.DateRange(from.format(DAM_DATE_FORMAT),
				to.format(DAM_DATE_FORMAT)));
		facets.add(lastChanged);

		// Brand facets
		DamTechPubSearchRequest.FacetField channelFolder = new DamTechPubSearchRequest.FacetField("channelFolder",
				List.of(brand.getChannelFolder()));
		channelFolder.setRecursive(Boolean.TRUE);
		facets.add(channelFolder);

		for (TechManualsProperties.FacetValue facetValue : brand.parseFacets()) {
			DamTechPubSearchRequest.FacetField facet = new DamTechPubSearchRequest.FacetField(facetValue.guid(),
					List.of(facetValue.value()));
			facet.setOperation(OPERATION_OR);
			facets.add(facet);
		}

		// Audience facet: positive values for the existing branch, or empty-only for Hinowa.
		TechManualsProperties.Audience audience = dam.getAudience();
		if (blankAudience) {
			DamTechPubSearchRequest.FacetField audienceFacet =
					new DamTechPubSearchRequest.FacetField(audience.getGuid(), new ArrayList<>());
			audienceFacet.setOperation(OPERATION_OR);
			audienceFacet.setMissingValueHandling("OnlyShowEmpty");
			facets.add(audienceFacet);
		} else {
			List<String> audienceValues = customerType == CustomerType.TRADITIONAL
					? audience.getTraditional()
					: audience.getRetail();
			DamTechPubSearchRequest.FacetField audienceFacet =
					new DamTechPubSearchRequest.FacetField(audience.getGuid(), new ArrayList<>(audienceValues));
			audienceFacet.setOperation(OPERATION_OR);
			facets.add(audienceFacet);
		}

		DamTechPubSearchRequest request = new DamTechPubSearchRequest();
		request.setFacetFields(facets);
		request.setMetaFieldItemGuids(new ArrayList<>(dam.getMetaFieldItemGuids()));
		request.setCount(dam.getPageSize());
		request.setSkip(0);
		request.setSortBy(List.of(new DamTechPubSearchRequest.SortBy(SORT_BY_KEY, SORT_ORDER)));
		request.setFormatIds(new ArrayList<>(dam.getFormatIds()));
		request.setCalculateTrueCount(true);
		return request;
	}

	private List<String> trimAll(List<String> values) {
		List<String> result = new ArrayList<>();
		for (String value : values) {
			if (StringUtils.isNotBlank(value)) {
				result.add(value.trim());
			}
		}
		return result;
	}

	// --------------------------------------------------------------- pagination

	private List<DamTechPubItem> fetchAllPages(String brand, DamTechPubSearchRequest request,
			AtomicReference<String> token, String customerNumber) {
		int pageSize = properties.getDam().getPageSize();
		List<DamTechPubItem> items = new ArrayList<>();
		int skip = 0;
		boolean firstPage = true;

		while (true) {
			request.setSkip(skip);
			String json = toJson(request);
			if (firstPage) {
				LOG.info("[TechManuals][customer={}][brand={}] DAM request: {}", customerNumber, brand, json);
				firstPage = false;
			}

			DamTechPubSearchResponse page = fetchPageWithRetry(brand, skip, json, token);
			List<DamTechPubItem> pageItems = page.getItems() != null ? page.getItems() : List.of();
			int trueTotal = page.getTrueTotal() != null ? page.getTrueTotal()
					: (page.getTotal() != null ? page.getTotal() : 0);
			items.addAll(pageItems);
			LOG.info("[TechManuals][brand={}] page skip={} returned {} item(s) (trueTotal={})", brand, skip,
					pageItems.size(), trueTotal);

			skip += pageSize;
			if (pageItems.isEmpty() || skip >= trueTotal) {
				break;
			}
		}
		return items;
	}

	// -------------------------------------------------------------------- retry

	private DamTechPubSearchResponse fetchPageWithRetry(String brand, int skip, String json,
			AtomicReference<String> token) {
		TechManualsProperties.Retry retry = properties.getDam().getRetry();
		int maxAttempts = Math.max(1, retry.getMaxAttempts());
		Exception lastError = null;

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			String usedToken = token.get();
			boolean refreshedToken = false;
			try {
				DamTechPubSearchResponse response = webClientV5.post()
						.uri(searchUrlV5)
						.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
						.header(HttpHeaders.AUTHORIZATION, "AccessKey " + usedToken)
						.bodyValue(json)
						.retrieve()
						.bodyToMono(DamTechPubSearchResponse.class)
						.block();
				if (response == null) {
					throw new IllegalStateException("Empty response body from DAM");
				}
				if (Boolean.TRUE.equals(response.getHasError())) {
					throw new IllegalStateException("DAM returned hasError=true: " + response.getErrorMessage());
				}
				if (attempt > 1) {
					LOG.info("[TechManuals][brand={}][skip={}] DAM attempt {}/{} succeeded", brand, skip, attempt,
							maxAttempts);
				}
				return response;
			} catch (WebClientResponseException ex) {
				int status = ex.getStatusCode().value();
				if (status == 400) {
					LOG.error("[TechManuals][brand={}][skip={}] DAM attempt {}/{} failed with 400, not retrying. "
							+ "Response: {}", brand, skip, attempt, maxAttempts, ex.getResponseBodyAsString());
					throw serviceException("DAM rejected the search request (400) for brand " + brand);
				}
				lastError = ex;
				if (status == 401) {
					LOG.warn("[TechManuals][brand={}][skip={}] DAM attempt {}/{} failed: status=401, refreshing access key",
							brand, skip, attempt, maxAttempts);
					refreshedToken = refreshToken(token, usedToken, brand);
				} else {
					LOG.warn("[TechManuals][brand={}][skip={}] DAM attempt {}/{} failed: status={} msg={}", brand, skip,
							attempt, maxAttempts, status, ex.getMessage());
				}
			} catch (Exception ex) {
				lastError = ex;
				LOG.warn("[TechManuals][brand={}][skip={}] DAM attempt {}/{} failed: msg={}", brand, skip, attempt,
						maxAttempts, ex.getMessage());
			}

			if (attempt < maxAttempts && !refreshedToken) {
				sleepBeforeRetry(retry.getBackoffMs() * attempt, brand);
			}
		}

		LOG.error("[TechManuals][brand={}][skip={}] DAM call failed after {} attempts", brand, skip, maxAttempts,
				lastError);
		throw serviceException("DAM call failed after " + maxAttempts + " attempts for brand " + brand);
	}

	/** Refreshes the shared access key once, even when several brand threads get a 401 together. */
	private boolean refreshToken(AtomicReference<String> token, String expiredToken, String brand) {
		synchronized (token) {
			if (!StringUtils.equals(token.get(), expiredToken)) {
				return true; // another thread already refreshed it
			}
			try {
				token.set(damService.getAccessKeyV5(true));
				return true;
			} catch (Exception ex) {
				LOG.warn("[TechManuals][brand={}] Failed to refresh DAM access key: {}", brand, ex.getMessage());
				return false;
			}
		}
	}

	private void sleepBeforeRetry(long millis, String brand) {
		if (millis <= 0) {
			return;
		}
		try {
			Thread.sleep(millis);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw serviceException("Interrupted while retrying DAM call for brand " + brand);
		}
	}

	// ------------------------------------------------------- special serial

	private int applySpecialSerialNumbers(List<UpdatedTechManualDTO> manuals, String customerNumber) {
		Map<UpdatedTechManualDTO, String> brandByManual = new LinkedHashMap<>();
		Set<ManualBrandRef> refs = new LinkedHashSet<>();
		for (UpdatedTechManualDTO dto : manuals) {
			String brand = null;
			for (String manualCode : dto.getManualCode()) {
				brand = resolveSpecialSerialBrand(manualCode);
				if (brand != null) {
					break;
				}
			}
			if (brand != null && StringUtils.isNotBlank(dto.getPublicationNumber())) {
				brandByManual.put(dto, brand);
				refs.add(new ManualBrandRef(dto.getPublicationNumber().trim(), brand));
			}
		}
		if (refs.isEmpty()) {
			LOG.info("[TechManuals][customer={}] No special serial number manuals; skipping stored procedure",
					customerNumber);
			return 0;
		}

		Map<String, String> serialNumbers = manualSerialNumberRepository
				.getSerialNumbersByManual(new ArrayList<>(refs));
		int matches = 0;
		for (UpdatedTechManualDTO dto : brandByManual.keySet()) {
			String serialNumber = serialNumbers.getOrDefault(dto.getPublicationNumber().trim(), "");
			dto.setSpecialSerialNumber(serialNumber);
			if (StringUtils.isNotEmpty(serialNumber)) {
				matches++;
			}
		}
		return matches;
	}

	/**
	 * Returns the Brand value to send to the stored procedure for a manualCode label
	 * (case-insensitive), or null when the label is not a special serial number brand.
	 */
	private static String resolveSpecialSerialBrand(String manualCode) {
		if (StringUtils.isBlank(manualCode)) {
			return null;
		}
		String code = manualCode.trim();
		if (MANUAL_CODE_AUSA.equalsIgnoreCase(code)) {
			return SP_BRAND_AUSA;
		}
		if (MANUAL_CODE_HINOWA.equalsIgnoreCase(code)) {
			return SP_BRAND_HINOWA;
		}
		return null;
	}

	// -------------------------------------------------------------------- flags

	private void evaluateFlags(UpdatedTechManualDTO dto, String uploadDate, Long assetId, LocalDate fromDate,
			LocalDate toDate) {
		if (StringUtils.isBlank(uploadDate)) {
			LOG.warn("[TechManuals] Asset {} has no uploadDate; flags left false", assetId);
			return;
		}
		LocalDate uploadDay;
		try {
			uploadDay = Instant.parse(uploadDate.trim()).atZone(ZoneId.systemDefault()).toLocalDate();
		} catch (Exception ex) {
			LOG.warn("[TechManuals] Asset {} has unparseable uploadDate '{}'; flags left false", assetId, uploadDate);
			return;
		}

		boolean inWindow = !uploadDay.isBefore(fromDate) && !uploadDay.isAfter(toDate);
		boolean isNew = inWindow && "A".equalsIgnoreCase(StringUtils.trimToEmpty(dto.getRevision()));
		dto.setNew(isNew);
		dto.setUpdated(inWindow && !isNew);
		dto.setMetaUpdated(!inWindow);
	}

	// ------------------------------------------------------------------ helpers

	private String toJson(DamTechPubSearchRequest request) {
		try {
			return objectMapper.writeValueAsString(request);
		} catch (JsonProcessingException ex) {
			throw serviceException("Failed to serialize DAM search request: " + ex.getOriginalMessage());
		}
	}

	private ServiceException serviceException(String message) {
		return new ServiceException(new ErrorMessage(500, WholeGoodsConstants.APP_NAME,
				WholeGoodsConstants.TECH_MANUALS_SERVICE, message, message, null), message);
	}

	private static boolean isHinowaBrand(String brand) {
		return StringUtils.isNotBlank(brand) && MANUAL_CODE_HINOWA.equalsIgnoreCase(brand.trim());
	}

	private boolean isBlankAudienceMetadata(DamTechPubItem item) {
		if (item == null) {
			return false;
		}
		Map<String, DamTechPubMetaField> meta = item.getAdditionalMetadata();
		TechManualsProperties.Audience audience = properties.getDam().getAudience();
		if (meta == null || StringUtils.isBlank(audience.getGuid())) {
			return true;
		}
		DamTechPubMetaField field = meta.get(audience.getGuid().trim());
		if (field == null) {
			return true;
		}
		if (StringUtils.isNotBlank(field.getValue())) {
			return false;
		}
		if (field.getValues() == null || field.getValues().isEmpty()) {
			return true;
		}
		for (DamTechPubMetaOption option : field.getValues()) {
			if (option == null) {
				continue;
			}
			if (option.getComboId() != null || StringUtils.isNotBlank(option.getLabel())) {
				return false;
			}
		}
		return true;
	}

	// ------------------------------------------------------------------- DamQuery

	private record DamQuery(String brand, boolean blankAudience) {
		private String label() {
			return blankAudience ? brand + " [blank audience]" : brand;
		}
	}
}
