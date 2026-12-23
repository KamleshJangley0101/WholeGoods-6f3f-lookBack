package com.jlg.gateway.wholegoods.rest;

import com.jlg.gateway.wholegoods.GatewayWholeGoodsApplication;
import com.jlg.gateway.wholegoods.exception.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

import java.util.List;

public class WebClientErrorHandler {
    private static final Logger LOG = LoggerFactory.getLogger(GatewayWholeGoodsApplication.class);

    public static ExchangeFilterFunction boomiErrorHandler() {
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            switch (response.statusCode().value()) {
                case 400: {
                    return response.bodyToMono(String.class).flatMap(errorBody -> {
                        LOG.error("Processing bad Request -> 400 BAD REQUEST ERROR");
                        List<ErrorCode> errors = List.of(new ErrorCode(response.statusCode().toString(),
                                HttpStatus.valueOf(response.statusCode().value()).toString()));
                        String developerMessage = String.format("BadRequestException. %s", errorBody);
                        LOG.error("PROS Service returned error: {} {}. Error Response -->  \n{} ",
                                response.statusCode(), HttpStatus.valueOf(response.statusCode().value()), errorBody);
                        ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), "SERVICE", null, errorBody,
                                developerMessage, errors);
                        return Mono.error(new BadRequestException(em));
                    });
                }
                case 401: {
                    LOG.error("401 UN-AUTHORIZED ERROR");
                    return Mono.just(response);
                }
                case 403: {
                    LOG.error("403 FORBIDDEN ERROR");
                    return Mono.just(response);
                }
                case 500: {
                    return response.bodyToMono(String.class).flatMap(errorBody -> {
                        LOG.error("500 INTERNAL SERVER ERROR");
                        List<ErrorCode> errors = List.of(new ErrorCode(response.statusCode().toString(),
                                HttpStatus.valueOf(response.statusCode().value()).toString()));
                        String eMessage = "REQUEST FAILED TO PROCESS . 500 INTERNAL SERVER ERROR.";
                        String developerMessage = "ServiceException. 500 INTERNAL SERVER ERROR.";
                        ErrorMessage em = new ErrorMessage(HttpStatus.INTERNAL_SERVER_ERROR.value(), "PROS", null,
                                eMessage, developerMessage, errors);
                        return Mono.error(new ServiceException(em));
                    });
                }
                case 404: {
                    LOG.error("404 NOT_FOUND ERROR");
                    return Mono.just(response);
                }
                default:
                    return Mono.just(response);
            }
        });
    }

    public static ExchangeFilterFunction prosErrorHandler() {
        return ExchangeFilterFunction.ofResponseProcessor(response -> {
            switch (response.statusCode().value()) {
                case 400: {
                    return response.bodyToMono(String.class).flatMap(errorBody -> {
                        LOG.error("Pros Service -> 400 BAD REQUEST ERROR");
                        List<ErrorCode> errors = List.of(new ErrorCode(response.statusCode().toString(),
                                HttpStatus.valueOf(response.statusCode().value()).toString()));
                        String developerMessage = String.format("PROS Service : FAIL. BadRequestException. %s",
                                errorBody);
                        LOG.error("PROS Service returned error: {} {}. Error Response -->  \n{} ",
                                response.statusCode(), HttpStatus.valueOf(response.statusCode().value()), errorBody);
                        ErrorMessage em = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), "PROS", null, errorBody,
                                developerMessage, errors);
                        return Mono.error(new BadRequestException(em));
                    });
                }
                case 401: {
                    LOG.error("Pros Service -> 401 UN-AUTHORIZED ERROR");
                    return Mono.just(response);
                }
                case 403: {
                    LOG.error("Pros Service -> 403 FORBIDDEN ERROR");
                    return Mono.just(response);
                }
                case 500: {
                    return response.bodyToMono(String.class).flatMap(errorBody -> {
                        LOG.error("Pros Service -> 500 INTERNAL SERVER ERROR");
                        List<ErrorCode> errors = List.of(new ErrorCode(response.statusCode().toString(),
                                HttpStatus.valueOf(response.statusCode().value()).toString()));
                        String eMessage = "REQUEST FAILED TO PROCESS BY PROS SERVICE. 500 INTERNAL SERVER ERROR.";
                        String developerMessage = "PROS Service : FAIL. ServiceException. 500 INTERNAL SERVER ERROR.";
                        ErrorMessage em = new ErrorMessage(HttpStatus.INTERNAL_SERVER_ERROR.value(), "PROS", null,
                                eMessage, developerMessage, errors);
                        return Mono.error(new ServiceException(em));
                    });
                }
                case 404: {
                    return response.bodyToMono(String.class).flatMap(errorBody -> {
                        LOG.error("PROS Service -> 404 NOT_FOUND ERROR");
                        List<ErrorCode> errors = List.of(new ErrorCode(response.statusCode().toString(),
                                HttpStatus.valueOf(response.statusCode().value()).toString()));
                        String eMessage = String.format(
                                "REQUEST FAILED TO PROCESS BY PROS SERVICE. 404 ERROR. \n Reason : " + errorBody);
                        String developerMessage = "PROS Service : FAIL. NoDataFoundException. 404 No Data Found for the request.";
                        ErrorMessage em = new ErrorMessage(HttpStatus.NOT_FOUND.value(), "PROS", null, eMessage,
                                developerMessage, errors);
                        return Mono.error(new NoDataFoundException(em));
                    });
                }
                default:
                    return Mono.just(response);
            }
        });
    }
}
