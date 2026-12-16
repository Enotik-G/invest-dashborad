package org.example.investdashborad.tinvest;

import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.*;

public class TInvestClient {
    private final RestClient client;
    private final String token;

    public TInvestClient(RestClient.Builder builder, String token) {
        this.client = builder.baseUrl("https://invest-public-api.tbank.ru/rest").build();
        this.token = token;
    }

    public String checkConnection() {
        try {
            getAccounts();
            return "Подключение установлено";
        } catch (BrokerException e) {
            return e.getMessage();
        }
    }

    public List<Account> getAccounts() {
        var result = post("UsersService/GetAccounts", Map.of("status", "ACCOUNT_STATUS_OPEN"),
                AccountsResponse.class);
        if (result.accounts() == null || result.accounts().stream()
                .anyMatch(a -> a == null || a.id() == null || a.id().isBlank())) {
            throw BrokerException.invalidResponse();
        }
        return result.accounts();
    }

    public PortfolioResponse getPortfolio(String accountId) {
        return post("OperationsService/GetPortfolio", Map.of("accountId", accountId, "currency", "RUB"),
                PortfolioResponse.class);
    }

    private <T> T post(String method, Object request, Class<T> type) {
        if (token.isBlank()) {
            throw new BrokerException(SERVICE_UNAVAILABLE, "Не задан API_T_TOKEN");
        }
        try {
            T result = client.post()
                    .uri("/tinkoff.public.invest.api.contract.v1." + method)
                    .headers(headers -> headers.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(type);
            if (result == null) {
                throw BrokerException.invalidResponse();
            }
            return result;
        } catch (RestClientResponseException e) {
            throw switch (e.getStatusCode().value()) {
                case 401, 403 -> new BrokerException(BAD_GATEWAY, "Проверьте токен и права доступа");
                case 429 -> new BrokerException(TOO_MANY_REQUESTS, "Превышен лимит запросов");
                default -> new BrokerException(BAD_GATEWAY, "Ошибка API, HTTP " + e.getStatusCode().value());
            };
        } catch (ResourceAccessException e) {
            throw new BrokerException(SERVICE_UNAVAILABLE, "Ошибка сети или TLS");
        } catch (RestClientException e) {
            throw BrokerException.invalidResponse();
        }
    }

    private record AccountsResponse(List<Account> accounts) {}
    public record Account(String id, String name, String type) {}
}
