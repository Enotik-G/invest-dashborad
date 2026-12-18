package org.example.investdashborad;

import org.example.investdashborad.application.BrokerGateway;
import org.example.investdashborad.application.SnapshotRepository;
import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.example.investdashborad.domain.Snapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {"API_T_TOKEN=", "history.enabled=true",
        "spring.datasource.url=${test.db.url}", "spring.datasource.username=invest",
        "spring.datasource.password=${TEST_DB_PASSWORD:}"})
@ActiveProfiles("postgres")
@EnabledIfSystemProperty(named = "test.db.url", matches = "jdbc:postgresql:.*")
class PostgresSnapshotTests {
    private static final String ACCOUNT = "test-" + UUID.randomUUID();

    @TestConfiguration
    static class TestBroker {
        @Bean
        @Primary
        BrokerGateway fakeBroker() {
            return new BrokerGateway() {
                public List<Account> getAccounts() {
                    return List.of(new Account(ACCOUNT, "Demo", "test"));
                }

                public Portfolio getPortfolio(String accountId) {
                    return new Portfolio(BigDecimal.TEN, null, null, null, List.of(), List.of());
                }
            };
        }
    }

    @Test
    void scheduledSnapshotIsVisibleThroughApi(@Autowired WebApplicationContext context,
                                             @Autowired JdbcClient jdbc) {
        var mvc = MockMvcBuilders.webAppContextSetup(context).build();
        try {
            await().atMost(5, TimeUnit.SECONDS).untilAsserted(() ->
                    mvc.perform(get("/api/accounts/{id}/history", ACCOUNT))
                            .andExpect(status().isOk())
                            .andExpect(jsonPath("$[0].totalRub").value(10)));
        } finally {
            jdbc.sql("DELETE FROM portfolio_snapshot WHERE account_id = ?").param(ACCOUNT).update();
        }
    }

    @Autowired
    private SnapshotRepository repository;

    @Test
    @Transactional
    void isolatesAccountsAndReturnsOrderedPointsWithoutDuplicates() {
        var time = Instant.parse("2026-01-01T10:00:00Z");
        var first = new Snapshot(time, new BigDecimal("987.000000001"));
        var second = new Snapshot(time.plusSeconds(3600), BigDecimal.TEN);
        repository.save("account-b", first);
        repository.save("account-a", second);
        repository.save("account-a", new Snapshot(time.plusSeconds(3610), BigDecimal.ZERO));
        repository.save("account-a", first);
        repository.save("account-a", first);
        repository.save("account-a", new Snapshot(time.minusSeconds(1), BigDecimal.ZERO));

        assertEquals(List.of(first, second), repository.findSince("account-a", time));
    }
}
