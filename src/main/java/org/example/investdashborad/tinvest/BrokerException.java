package org.example.investdashborad.tinvest;

import org.springframework.http.HttpStatus;

public class BrokerException extends RuntimeException {
    private final HttpStatus status;

    public BrokerException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }

    public static BrokerException invalidResponse() {
        return new BrokerException(HttpStatus.BAD_GATEWAY, "Некорректный ответ API");
    }
}
