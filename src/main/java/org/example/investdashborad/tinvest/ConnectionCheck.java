package org.example.investdashborad.tinvest;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.application.BrokerGateway;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "tinvest.check", havingValue = "true")
class ConnectionCheck implements ApplicationRunner {
    private final BrokerGateway broker;

    ConnectionCheck(BrokerGateway broker) {
        this.broker = broker;
    }

    @Override
    public void run(ApplicationArguments args) {
        LoggerFactory.getLogger(ConnectionCheck.class).info("Т-Инвестиции — {}", checkConnection());
    }

    String checkConnection() {
        try {
            broker.getAccounts();
            return "Подключение установлено";
        } catch (BrokerException e) {
            return e.getMessage();
        }
    }
}
