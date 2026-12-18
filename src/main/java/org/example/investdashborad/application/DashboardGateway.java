package org.example.investdashborad.application;

import org.example.investdashborad.domain.Account;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface DashboardGateway {
    record Flow(Instant date, BigDecimal amountRub) {}

    BigDecimal freeRub(String accountId);
    List<Flow> cashFlows(Account account);
    String instrumentName(String uid);
}
