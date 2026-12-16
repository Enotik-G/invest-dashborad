package org.example.investdashborad.tinvest;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.application.BrokerGateway;
import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

import static org.example.investdashborad.application.BrokerException.Reason.*;

public class TInvestClient implements BrokerGateway {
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

    @Override
    public List<Account> getAccounts() {
        var result = post("UsersService/GetAccounts", Map.of("status", "ACCOUNT_STATUS_OPEN"),
                AccountsResponse.class);
        if (result.accounts() == null || result.accounts().stream()
                .anyMatch(a -> a == null || a.id() == null || a.id().isBlank())) {
            throw BrokerException.invalidResponse();
        }
        return result.accounts();
    }

    @Override
    public Portfolio getPortfolio(String accountId) {
        return PortfolioMapper.from(post("OperationsService/GetPortfolio", Map.of("accountId", accountId, "currency", "RUB"),
                PortfolioResponse.class));
    }

    private <T> T post(String method, Object request, Class<T> type) {
        if (token.isBlank()) {
            throw new BrokerException(CONFIGURATION, "Не задан API_T_TOKEN");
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
                case 401, 403 -> new BrokerException(ACCESS, "Проверьте токен и права доступа");
                case 429 -> new BrokerException(LIMIT, "Превышен лимит запросов");
                default -> new BrokerException(UPSTREAM, "Ошибка API, HTTP " + e.getStatusCode().value());
            };
        } catch (ResourceAccessException e) {
            throw new BrokerException(NETWORK, "Ошибка сети или TLS");
        } catch (RestClientException e) {
            throw BrokerException.invalidResponse();
        }
    }

    private record AccountsResponse(List<Account> accounts) {}
}
