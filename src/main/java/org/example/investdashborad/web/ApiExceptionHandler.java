package org.example.investdashborad.web;

import org.example.investdashborad.application.BrokerException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

import static org.springframework.http.HttpStatus.*;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler
    public ResponseEntity<Map<String, String>> handle(BrokerException error) {
        var status = switch (error.reason()) {
            case NETWORK, CONFIGURATION -> SERVICE_UNAVAILABLE;
            case LIMIT -> TOO_MANY_REQUESTS;
            case ACCESS, INVALID_RESPONSE, UPSTREAM -> BAD_GATEWAY;
        };
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .body(Map.of("error", error.getMessage()));
    }
}
