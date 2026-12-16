package org.example.investdashborad;

import org.example.investdashborad.tinvest.BrokerException;
import org.example.investdashborad.tinvest.TInvestClient;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final TInvestClient client;

    public AccountController(TInvestClient client) {
        this.client = client;
    }

    @GetMapping
    public ResponseEntity<List<TInvestClient.Account>> accounts() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(client.getAccounts());
    }

    @GetMapping("/{accountId}/portfolio")
    public ResponseEntity<Portfolio> portfolio(@PathVariable String accountId) {
        var portfolio = Portfolio.from(client.getPortfolio(accountId));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(portfolio);
    }

    @ExceptionHandler
    public ResponseEntity<Map<String, String>> handle(BrokerException error) {
        return ResponseEntity.status(error.status()).cacheControl(CacheControl.noStore())
                .body(Map.of("error", error.getMessage()));
    }
}
