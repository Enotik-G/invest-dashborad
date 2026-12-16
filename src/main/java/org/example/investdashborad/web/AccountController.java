package org.example.investdashborad.web;

import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.example.investdashborad.application.BrokerGateway;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final BrokerGateway client;

    public AccountController(BrokerGateway client) {
        this.client = client;
    }

    @GetMapping
    public ResponseEntity<List<Account>> accounts() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(client.getAccounts());
    }

    @GetMapping("/{accountId}/portfolio")
    public ResponseEntity<Portfolio> portfolio(@PathVariable String accountId) {
        var portfolio = client.getPortfolio(accountId);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(portfolio);
    }
}
