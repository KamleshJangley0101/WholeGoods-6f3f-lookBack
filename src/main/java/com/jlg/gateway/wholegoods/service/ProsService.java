package com.jlg.gateway.wholegoods.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.jlg.gateway.wholegoods.dto.*;
import com.jlg.gateway.wholegoods.email.FileUploadErrorEmail;
import com.jlg.gateway.wholegoods.exception.ErrorMessage;
import com.jlg.gateway.wholegoods.exception.ServiceException;
import com.jlg.gateway.wholegoods.rest.WebClientFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import javax.net.ssl.SSLException;
import java.io.IOException;
import java.util.*;

@Service
public class ProsService {

    private static final ObjectWriter ow = new ObjectMapper().writer();
    private static final Logger LOG = LoggerFactory.getLogger(ProsService.class);
    final WebClient webClient;
    final FileUploadErrorEmail emailService;

    @Value("${pros.service.createSlot}")
    private String createSlotUrl;
    @Value("${pros.service.upload}")
    private String uploadUrl;
    @Value("${pros.service.launchUpload}")
    private String launchUploadUrl;
    @Value("${pros.service.progress}")
    private String progressUrl;
    @Value("${pros.service.uploadv2}")
    private String uploadV2Url;
    @Value("${email.error.to:}")
    private String emailTo;
    @Value("${pros.emailFrom}")
    private String emailFrom;
    @Value("${pros.auth}")
    private String auth;

    @Autowired
    public ProsService(WebClientFactory webClientFactory, FileUploadErrorEmail emailService) throws SSLException {
        this.webClient = webClientFactory.createProsWebClient();
        this.emailService = emailService;
    }

    @Async
    public void uploadFile(MultipartFile file) {
        try {                    
            LOG.info("Uploading file : {} to PROS", file.getOriginalFilename());
            String slotId = createSlot();
            sendFile(file, slotId);
            launchFile(slotId);
            checkProgress(file.getOriginalFilename(), slotId);
            LOG.info("Uploading file : {} to PROS Completed", file.getOriginalFilename());            
        } catch (Exception e) {
            LOG.error("Error sending file to PROS. ", e);
            emailService.sendEmail(file.getOriginalFilename(), e.getMessage());
        }
    }

    public ProsFileUploadResponseDTO uploadFileV2(MultipartFile file, Boolean createVersion) throws IOException {
        long fileSizeInBytes = file.getSize();
        long fileSizeInKB = fileSizeInBytes / 1024;
        long fileSizeInMB = fileSizeInKB / 1024;
        ProsFileUploadResponseDTO httpStatusMono = null;

        LOG.info("V2 Uploading file : {} to PROS. File size : {}", file.getOriginalFilename(), fileSizeInMB);
        String jsonRequest = ow.writeValueAsString(
                getProsFileUploadRequest(file.getOriginalFilename(), createVersion));

        LOG.info("Sending file : {}", file.getOriginalFilename() + "  to " + uploadV2Url);
        LOG.info("Request body : {}", jsonRequest);

        HttpHeaders jsonHeader = new HttpHeaders();
        jsonHeader.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> jsonEntity = new HttpEntity<String>(jsonRequest, jsonHeader);

        MultipartBodyBuilder builder = new MultipartBodyBuilder();
        builder.part("importFile", file.getResource());
        builder.part("options", jsonEntity);
        MultiValueMap<String, HttpEntity<?>> map = builder.build();
        httpStatusMono = webClient.post().uri(uploadV2Url).contentType(MediaType.MULTIPART_FORM_DATA)
                .header("Authorization", "Basic " + auth).body(BodyInserters.fromMultipartData(map))
                .exchangeToMono(response -> {
                    if (response.statusCode().equals(HttpStatus.OK)) {
                        return response.bodyToMono(ProsFileUploadResponseDTO.class);
                    } else {
                        Mono<String> errorResponse = response.bodyToMono(String.class);
                        errorResponse.subscribe(s -> {
                            LOG.error("Error sending file to PROS V2. -> " + s);
                            String errorMessage = String.format("%s returned error. \n Reason: %s.", "PROS", s);
                            throw new ServiceException(
                                    new ErrorMessage(500, "PROS", "UploadFile", errorMessage, null, null));
                        });
                        return null;
                    }
                }).block();
        LOG.info("V2 Uploading file : {} to PROS Completed following id returned : {}", file.getOriginalFilename(),
                httpStatusMono.getId());
        return httpStatusMono;
    }

    private void launchFile(String slotId) {
        String targetUrl = launchUploadUrl;
        try {
            LOG.info("Launch upload file for slotId : {}", slotId);
            targetUrl = targetUrl.replace("{sold_id}", slotId);
            ProsFileLaunchRequestDTO request = new ProsFileLaunchRequestDTO();
            VersionInfo version = new VersionInfo();
            version.setName("Working version");
            version.setWorking(true);
            ImportOption importOption = new ImportOption();
            importOption.setActivateConflictFileGeneration(false);
            importOption.setCreateWorkspace(false);
            importOption.setImportType("IMPORT_OVERRIDE_CHANGES");
            request.setVersionInfo(version);
            request.setImportOption(importOption);
            var headers = getRequestHeader();
            webClient.put().uri(targetUrl).body(Mono.just(request), ProsFileLaunchRequestDTO.class)
                    .headers(h -> h.addAll(headers));

            LOG.info("Launch upload file for slotId : {} completed", slotId);
        } catch (Exception e) {
            LOG.error("Error invoking launch upload file for slotId: {} ", slotId, e);
            throw e;
        }
    }

    private void checkProgress(String fileName, String slotId) throws Exception {
        ResponseEntity<ProsStatusResponseDTO> response = null;

        try {
            LOG.info("Checking progress on file upload for file : {}, slotId : {}", fileName, slotId);
            int retryCount = 0;
            int maxRetryCount = 3;
            while (retryCount++ < maxRetryCount) {
                var headers = getRequestHeader();
                response = webClient.get().uri(progressUrl).headers(h -> h.addAll(headers)).retrieve()
                        .toEntity(ProsStatusResponseDTO.class).block();
                String responseStatus = Objects.requireNonNull(response)
                        .getBody() == null ? "NO_REPONSE" :response.getBody().getState();
                LOG.info("Response status : {}", responseStatus);
                if (response.getBody() != null && response.getBody().getSlot() != null) {
                    if (response.getBody().getState().equalsIgnoreCase("FAILED")) {
                        LOG.error("Service returned FAILED message. Not retrying.");
                        throw new Exception("PROS Check Progress service returned FAILED message");
                    }
                    if (response.getBody().getState().equalsIgnoreCase("SUCCEEDED")) {
                        String responseSlotId = response.getBody().getSlot().getId();
                        String responseFileName = response.getBody().getOriginalFileName();
                        LOG.info("Expected SlotId : {} | Response SlotId : {}", slotId, responseSlotId);
                        LOG.info("Expected FileName : {} | Response FileName : {}", fileName, responseFileName);
                        if (slotId.equalsIgnoreCase(responseSlotId) && fileName.equalsIgnoreCase(responseFileName)) {
                            LOG.info("File upload for file : {}, slotId : {} completed", fileName, slotId);
                            break;
                        } else {
                            LOG.info("Incorrect fileName and/ or slotId. Retry.");
                        }
                    } else {
                        LOG.info("Service did not return SUCCEEDED message. Returned status : " + responseStatus);
                    }
                } else {
                    LOG.info("Service did not return response.");
                }
                LOG.info("Wait for a minute before retry.");
                Thread.sleep(60 * 1000);
            }

        } catch (Exception e) {
            LOG.error("Error checking status for file : {} | slotId : {} ", fileName, slotId, e);
            throw e;
        }
    }

    private void sendFile(MultipartFile file, String slotId) throws IOException {
        String targetUrl = uploadUrl;
        try {
            LOG.info("Sending file : {}", file.getOriginalFilename());
            targetUrl = targetUrl.replace("{sold_id}", slotId);
            String xmlFile = new String(file.getBytes());
            xmlFile = xmlFile.substring(xmlFile.indexOf("<export"));
            xmlFile.trim();
            var headers = getFileUploadRequestHeader(file.getOriginalFilename());
            webClient.put().uri(targetUrl).body(Mono.just(xmlFile), String.class).headers(h -> h.addAll(headers));
            LOG.info("File : {} uploaded successfully", file.getOriginalFilename());
        } catch (Exception e) {
            LOG.error("Error uploading file : {} ", file.getOriginalFilename(), e);
            throw e;
        }
    }

    private ProsFileUploadRequestDTO getProsFileUploadRequest(String fileName, boolean createVersion) {
        ProsFileUploadRequestDTO request = new ProsFileUploadRequestDTO();
        request.setRequestId(UUID.randomUUID().toString());
        request.setImportOption(getProsImportOption(fileName));
        if (createVersion) {
            request.setVersionOption(getProsVersionOption(fileName));
            request.setNotifOption(getProsNotifyOption());
        }
        return request;
    }

    private ProsNotifyOption getProsNotifyOption() {
        ProsNotifyOption request = new ProsNotifyOption();
        request.setNotifEmail(getProsNotifyEmailOption());

        return request;
    }

    private ProsNotifyEmailOption getProsNotifyEmailOption() {
        List<String> emailToList = Arrays.asList(emailTo.split(",", -1));
        ProsNotifyEmailOption request = new ProsNotifyEmailOption();
        request.setSmtpHost("smtp.proscloud.com");
        request.setSmtpPort(25);
        request.setFrom(emailFrom);
        request.setTo(emailToList);
        request.setSubject("Result Process Eximp : ${requestId}");
        request.setBody(
                "Transaction ${requestId} : <br/> Started : ${startDate}, Ended : ${endDate} <br/> Status: ${status} <br/> ${errorMessage} <br/> Export slotid : ${exportSlotID}");
        return request;
    }

    private ProsVersionOption getProsVersionOption(String fileName) {
        Date today = Calendar.getInstance().getTime();

        ProsVersionOption request = new ProsVersionOption();
        String version = fileName + ":" + new Random().nextInt();
        request.setLabel(version);
        request.setDate(today.getTime());
        request.setDescription("Version for file - " + version);
        return request;
    }

    private ProsImportOption getProsImportOption(String fileName) {
        ProsImportOption request = new ProsImportOption();
        request.setImportType("IMPORT_OVERRIDE_CHANGES");
        request.setFilename(fileName);
        request.setActivateConflictFileGeneration(true);
        request.setCreateWorkspace(true);
        request.setImportVersion("WORKING");
        return request;
    }

    private String createSlot() {
        LOG.info("Creating a slot");
        String slotId;
        ResponseEntity<ProsCreateSlotResponseDTO> response = null;
        var headers = getRequestHeader();
        response = webClient.post().uri(createSlotUrl).headers(h -> h.addAll(headers)).retrieve()
                .toEntity(ProsCreateSlotResponseDTO.class).block();
        slotId = Objects.requireNonNull(Objects.requireNonNull(response).getBody()).getId();
        LOG.info("Slot created : {}", slotId);
       
        return slotId;
    }

    public MultiValueMap<String, String> getRequestHeader() {
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        headers.add("Content-Type", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Accept", MediaType.APPLICATION_JSON_VALUE);
        headers.add("Authorization", "Basic " + auth);
        return headers;
    }

    public MultiValueMap<String, String> getFileUploadRequestHeader(String fileName) {
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        headers.add("Content-Type", MediaType.APPLICATION_OCTET_STREAM_VALUE);
        headers.add("Content-Disposition", "filename=\"" + fileName + "\"");
        headers.add("Authorization", "Basic " + auth);
        return headers;
    }

    public MultiValueMap<String, String> getFileUploadRequestHeaderV2() {
        MultiValueMap<String, String> headers = new LinkedMultiValueMap<String, String>();
        headers.add("Content-Type", MediaType.MULTIPART_FORM_DATA_VALUE);
        headers.add("Authorization", "Basic " + auth);
        return headers;
    }
}
