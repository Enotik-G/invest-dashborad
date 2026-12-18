package org.example.investdashborad.application;

public class BrokerException extends RuntimeException {
    public enum Reason { CONFIGURATION, ACCESS, LIMIT, NETWORK, INVALID_RESPONSE, UPSTREAM }

    private final Reason reason;

    public BrokerException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public static BrokerException invalidResponse() {
        return new BrokerException(Reason.INVALID_RESPONSE, "Некорректный ответ API");
    }
}
