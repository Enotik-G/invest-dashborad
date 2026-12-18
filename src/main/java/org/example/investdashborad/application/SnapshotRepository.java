package org.example.investdashborad.application;

import org.example.investdashborad.domain.Snapshot;

import java.time.Instant;
import java.util.List;

public interface SnapshotRepository {
    void save(String accountId, Snapshot snapshot);
    List<Snapshot> findSince(String accountId, Instant since);
}
