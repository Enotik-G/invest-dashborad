package org.example.investdashborad.tinvest;

import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

public class TInvestClient {
    private final RestClient client;
    private final String token;

    public TInvestClient(RestClient.Builder builder, String token) {
        this.client = builder.baseUrl("https://invest-public-api.tbank.ru/rest").build();
        this.token = token;
    }

    public String checkConnection() {
        if (token.isBlank()) {
            return "Не задан API_T_TOKEN";
        }

        try {
            var response = client.post()
                    .uri("/tinkoff.public.invest.api.contract.v1.UsersService/GetAccounts")
                    .headers(headers -> headers.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("status", "ACCOUNT_STATUS_OPEN"))
                    .retrieve()
                    .body(AccountsResponse.class);

            if (response == null || response.accounts() == null) {
                return "Некорректный ответ API";
            }
            return "Подключение установлено";
        } catch (RestClientResponseException e) {
            return switch (e.getStatusCode().value()) {
                case 401, 403 -> "Проверьте токен и права доступа";
                case 429 -> "Превышен лимит запросов";
                default -> "Ошибка API, HTTP " + e.getStatusCode().value();
            };
        } catch (ResourceAccessException e) {
            return "Ошибка сети или TLS";
        } catch (RestClientException e) {
            return "Некорректный ответ API";
        }
    }

    private record AccountsResponse(List<Account> accounts) {}
    private record Account(String id) {}
}
