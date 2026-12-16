package org.example.investdashborad;

import org.example.investdashborad.application.BrokerGateway;
import org.example.investdashborad.application.HistoryService;
import org.example.investdashborad.application.SnapshotRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;

@Configuration(proxyBeanMethods = false)
@Profile("postgres")
@EnableScheduling
class HistoryConfiguration {
    @Bean
    HistoryService historyService(BrokerGateway broker, SnapshotRepository snapshots) {
        return new HistoryService(broker, snapshots, Clock.systemUTC());
    }
}
