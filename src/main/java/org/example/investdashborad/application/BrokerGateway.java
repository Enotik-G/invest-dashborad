package org.example.investdashborad.application;

import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;

import java.util.List;

public interface BrokerGateway {
    List<Account> getAccounts();
    Portfolio getPortfolio(String accountId);
}
