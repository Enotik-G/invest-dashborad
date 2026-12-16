package org.example.investdashborad;

import org.example.investdashborad.tinvest.TInvestClient;
import org.example.investdashborad.web.AccountController;
import org.example.investdashborad.web.ApiExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

class PortfolioTests {
    private final RestClient.Builder builder = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final TInvestClient client = new TInvestClient(builder, "test-token");

    private org.springframework.test.web.servlet.ResultActions portfolio(String json) throws Exception {
        server.expect(requestTo("https://invest-public-api.tbank.ru/rest/tinkoff.public.invest.api.contract.v1.OperationsService/GetPortfolio"))
                .andExpect(content().json("{\"accountId\":\"001\",\"currency\":\"RUB\"}"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));
        return MockMvcBuilders.standaloneSetup(new AccountController(client))
                .setControllerAdvice(new ApiExceptionHandler()).build()
                .perform(get("/api/accounts/001/portfolio"));
    }

    @Test
    void separatesValuationFromInstrumentCurrency() throws Exception {
        portfolio("""
                {"totalAmountPortfolio":{"currency":"rub","units":"300"},
                 "expectedYield":{"units":"-1","nano":-250000000},
                 "dailyYield":{"currency":"rub","units":"0","nano":-500000000},
                 "totalAmountShares":{"currency":"rub","units":"100"},
                 "positions":[{"ticker":"TEST","quantity":{"units":"1","nano":500000000},
                 "currentPrice":{"currency":"usd","units":"10"}}]}
                """).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.yieldPercent").value(-1.25))
                .andExpect(jsonPath("$.dailyYield.value").value(-0.5))
                .andExpect(jsonPath("$.allocation[0].weightPercent").value(33.33))
                .andExpect(jsonPath("$.positions[0].quantity").value(1.5))
                .andExpect(jsonPath("$.positions[0].currentPrice.currency").value("usd"));
    }

    @Test
    void handlesEmptyPortfolio() throws Exception {
        portfolio("""
                {"totalAmountPortfolio":{"currency":"rub","units":"0"},"positions":[]}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.allocation").isEmpty());
    }

    @Test
    void rejectsWrongCurrency() throws Exception {
        portfolio("""
                {"totalAmountPortfolio":{"currency":"usd","units":"1"},"positions":[]}
                """).andExpect(status().isBadGateway());
    }
}
