package org.example.investdashborad.tinvest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class TInvestClientTests {
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final TInvestClient client = new TInvestClient(builder, "test-token");

    @Test
    void preservesStringAccountId() {
        server.expect(anything()).andRespond(withSuccess("""
                {"accounts":[{"id":"00123","name":"ИИС","type":"ACCOUNT_TYPE_TINKOFF_IIS","ignored":true}]}
                """, MediaType.APPLICATION_JSON));
        assertEquals("00123", client.getAccounts().getFirst().id());
    }

    @Test
    void acceptsEmptyAccountList() {
        server.expect(requestTo("https://invest-public-api.tbank.ru/rest/tinkoff.public.invest.api.contract.v1.UsersService/GetAccounts"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andExpect(content().json("{\"status\":\"ACCOUNT_STATUS_OPEN\"}"))
                .andRespond(withSuccess("{\"accounts\":[]}", MediaType.APPLICATION_JSON));

        assertEquals("Подключение установлено", new ConnectionCheck(client).checkConnection());
        server.verify();
    }

    @Test
    void skipsRequestWithoutToken() {
        assertEquals("Не задан API_T_TOKEN", new ConnectionCheck(new TInvestClient(builder, " ")).checkConnection());
        server.verify();
    }

    @ParameterizedTest
    @CsvSource({
            "401, Проверьте токен и права доступа",
            "403, Проверьте токен и права доступа",
            "429, Превышен лимит запросов"
    })
    void handlesRejection(int status, String expected) {
        server.expect(anything()).andRespond(withStatus(HttpStatus.valueOf(status)).body("private"));
        assertEquals(expected, new ConnectionCheck(client).checkConnection());
        server.verify();
    }

    @Test
    void rejectsMissingBody() {
        server.expect(anything()).andRespond(withSuccess());
        assertEquals("Некорректный ответ API", new ConnectionCheck(client).checkConnection());
    }

    @Test
    void handlesTimeout() {
        server.expect(anything()).andRespond(withException(new SocketTimeoutException()));
        assertEquals("Ошибка сети или TLS", new ConnectionCheck(client).checkConnection());
    }
}
