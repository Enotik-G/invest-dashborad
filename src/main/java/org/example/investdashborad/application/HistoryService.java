package org.example.investdashborad.application;

import org.example.investdashborad.domain.Snapshot;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

public class HistoryService {
    private final AccountService accounts;
    private final SnapshotRepository snapshots;
    private final Clock clock;

    public HistoryService(AccountService accounts, SnapshotRepository snapshots, Clock clock) {
        this.accounts = accounts;
        this.snapshots = snapshots;
        this.clock = clock;
    }

    public Optional<List<Snapshot>> history(String accountId, int days) {
        if (accounts.findOpen(accountId).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(snapshots.findSince(accountId, clock.instant().minus(days, ChronoUnit.DAYS)));
    }

    public int captureOpenAccounts() {
        int failed = 0;
        for (var account : accounts.openAccounts()) {
            try {
                var portfolio = accounts.portfolio(account);
                snapshots.save(account.id(), new Snapshot(clock.instant(), portfolio.totalRub()));
            } catch (BrokerException e) {
                switch (e.reason()) {
                    case INVALID_RESPONSE, UPSTREAM -> failed++;
                    default -> throw e;
                }
            }
        }
        return failed;
    }
}
