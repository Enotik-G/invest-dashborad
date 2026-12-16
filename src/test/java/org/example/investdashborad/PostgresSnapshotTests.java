package org.example.investdashborad;

import org.example.investdashborad.application.SnapshotRepository;
import org.example.investdashborad.domain.Snapshot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {"API_T_TOKEN=", "history.enabled=false",
        "spring.datasource.url=${test.db.url}", "spring.datasource.username=invest",
        "spring.datasource.password=${TEST_DB_PASSWORD:}"})
@ActiveProfiles("postgres")
@EnabledIfSystemProperty(named = "test.db.url", matches = "jdbc:postgresql:.*")
@Transactional
class PostgresSnapshotTests {
    @Autowired
    private SnapshotRepository repository;

    @Test
    void isolatesAccountsAndReturnsOrderedPointsWithoutDuplicates() {
        var time = Instant.parse("2026-01-01T10:00:00Z");
        var first = new Snapshot(time, new BigDecimal("987.000000001"));
        var second = new Snapshot(time.plusSeconds(3600), BigDecimal.TEN);
        repository.save("account-b", first);
        repository.save("account-a", second);
        repository.save("account-a", first);
        repository.save("account-a", first);
        repository.save("account-a", new Snapshot(time.minusSeconds(1), BigDecimal.ZERO));

        assertEquals(List.of(first, second), repository.findSince("account-a", time));
    }
}
