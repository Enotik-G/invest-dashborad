package org.example.investdashborad.application;

import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    private final BrokerGateway broker;

    public AccountService(BrokerGateway broker) {
        this.broker = broker;
    }

    public List<Account> openAccounts() {
        return broker.getAccounts();
    }

    public Optional<Account> findOpen(String accountId) {
        return openAccounts().stream().filter(account -> account.id().equals(accountId)).findFirst();
    }

    public Optional<Portfolio> portfolioForOpenAccount(String accountId) {
        return findOpen(accountId).map(this::portfolio);
    }

    Portfolio portfolio(Account account) {
        return broker.getPortfolio(account.id());
    }
}
