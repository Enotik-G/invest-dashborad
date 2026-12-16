package org.example.investdashborad.persistence;

import org.example.investdashborad.application.SnapshotRepository;
import org.example.investdashborad.domain.Snapshot;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@Profile("postgres")
class PostgresSnapshotRepository implements SnapshotRepository {
    private final JdbcClient jdbc;

    PostgresSnapshotRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void save(String accountId, Snapshot snapshot) {
        jdbc.sql("""
                INSERT INTO portfolio_snapshot (account_id, captured_at, total_rub)
                VALUES (?, ?, ?)
                ON CONFLICT (account_id, captured_at) DO NOTHING
                """)
                .params(accountId, Timestamp.from(snapshot.capturedAt()), snapshot.totalRub())
                .update();
    }

    @Override
    public List<Snapshot> findSince(String accountId, Instant since) {
        return jdbc.sql("""
                SELECT captured_at, total_rub FROM portfolio_snapshot
                WHERE account_id = ? AND captured_at >= ?
                ORDER BY captured_at
                """)
                .params(accountId, Timestamp.from(since))
                .query((row, index) -> new Snapshot(row.getTimestamp("captured_at").toInstant(),
                        row.getBigDecimal("total_rub")))
                .list();
    }
}
