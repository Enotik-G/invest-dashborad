package org.example.investdashborad.tinvest;

import org.example.investdashborad.domain.Account;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class DashboardAdapterTests {
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final DashboardAdapter adapter = new DashboardAdapter(new TInvestClient(builder, "test"));

    @Test
    void excludesForeignCash() {
        server.expect(anything()).andRespond(withSuccess("""
                {"money":[{"units":"10","currency":"usd"},{"units":"2","currency":"rub"}]}
                """, MediaType.APPLICATION_JSON));
        assertEquals(2, adapter.freeRub("01").intValueExact());
    }

    @Test
    void readsAllPagesAndSignsWithdrawals() {
        server.expect(anything()).andRespond(withSuccess("""
                {"items":[],"hasNext":true,"nextCursor":"next"}
                """, MediaType.APPLICATION_JSON));
        server.expect(jsonPath("$.cursor").value("next")).andRespond(withSuccess("""
                {"items":[{"date":"2026-01-02T00:00:00Z","type":"OPERATION_TYPE_OUTPUT",
                "payment":{"currency":"rub","units":"5"}}],"hasNext":false}
                """, MediaType.APPLICATION_JSON));
        var result = adapter.cashFlows(new Account("01", "test", "test", Instant.EPOCH));
        assertEquals(-5, result.getFirst().amountRub().intValueExact());
    }
}
