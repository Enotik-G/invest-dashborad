package org.example.investdashborad.web;

import org.example.investdashborad.application.AccountService;
import org.example.investdashborad.application.DashboardGateway;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DashboardController {
    private final AccountService accounts;
    private final DashboardGateway dashboard;

    public DashboardController(AccountService accounts, DashboardGateway dashboard) {
        this.accounts = accounts;
        this.dashboard = dashboard;
    }

    @GetMapping("/accounts/{id}/cash")
    public ResponseEntity<BigDecimal> cash(@PathVariable String id) {
        return accounts.findOpen(id).map(a -> noStore(dashboard.freeRub(a.id())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/accounts/{id}/flows")
    public ResponseEntity<List<DashboardGateway.Flow>> flows(@PathVariable String id) {
        return accounts.findOpen(id).map(a -> noStore(dashboard.cashFlows(a)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/instruments/{uid}/name")
    public String name(@PathVariable java.util.UUID uid) {
        return dashboard.instrumentName(uid.toString());
    }

    private static <T> ResponseEntity<T> noStore(T value) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(value);
    }
}
