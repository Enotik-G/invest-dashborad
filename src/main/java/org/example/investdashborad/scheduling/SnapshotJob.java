package org.example.investdashborad.scheduling;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.application.HistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("postgres")
@ConditionalOnProperty(name = "history.enabled", matchIfMissing = true)
class SnapshotJob {
    private static final Logger log = LoggerFactory.getLogger(SnapshotJob.class);
    private final HistoryService history;

    SnapshotJob(HistoryService history) {
        this.history = history;
    }

    @Scheduled(fixedDelayString = "PT1H")
    void capture() {
        try {
            if (history.captureOpenAccounts() > 0) {
                log.warn("Часть снимков портфеля пропущена");
            }
        } catch (BrokerException e) {
            log.warn("Сбор снимков остановлен — {}", e.reason());
        } catch (DataAccessException e) {
            log.error("Не удалось записать снимок в PostgreSQL");
        }
    }
}
