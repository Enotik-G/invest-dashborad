package org.example.investdashborad.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.investdashborad.application.HistoryService;
import org.example.investdashborad.domain.Snapshot;
import org.springframework.context.annotation.Profile;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Profile("postgres")
public class HistoryController {
    private final HistoryService service;

    public HistoryController(HistoryService service) {
        this.service = service;
    }

    @GetMapping("/api/accounts/{accountId}/history")
    public ResponseEntity<List<Snapshot>> history(@PathVariable String accountId,
            @RequestParam(defaultValue = "30") @Min(1) @Max(365) int days) {
        return service.history(accountId, days)
                .map(points -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(points))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
