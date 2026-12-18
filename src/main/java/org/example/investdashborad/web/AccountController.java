package org.example.investdashborad.web;

import org.example.investdashborad.application.AccountService;
import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountService accounts;

    public AccountController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping
    public ResponseEntity<List<Account>> accounts() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(accounts.openAccounts());
    }

    @GetMapping("/{accountId}/portfolio")
    public ResponseEntity<Portfolio> portfolio(@PathVariable String accountId) {
        return accounts.portfolioForOpenAccount(accountId)
                .map(portfolio -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(portfolio))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
