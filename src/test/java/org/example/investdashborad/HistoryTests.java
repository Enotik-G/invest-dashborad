package org.example.investdashborad;

import org.example.investdashborad.application.*;
import org.example.investdashborad.domain.Account;
import org.example.investdashborad.domain.Portfolio;
import org.example.investdashborad.domain.Snapshot;
import org.example.investdashborad.web.HistoryController;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class HistoryTests {
    private final BrokerGateway broker = mock(BrokerGateway.class);
    private final SnapshotRepository snapshots = mock(SnapshotRepository.class);
    private final Instant now = Instant.parse("2026-01-03T08:30:00Z");
    private final HistoryService service = new HistoryService(new AccountService(broker), snapshots, Clock.fixed(now, ZoneOffset.UTC));
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new HistoryController(service)).build();
    private final Account first = new Account("01", "First", "test");
    private final Account second = new Account("02", "Second", "test");

    @Test
    void skipsOneBrokenPortfolio() {
        when(broker.getAccounts()).thenReturn(List.of(first, second));
        when(broker.getPortfolio("01")).thenThrow(BrokerException.invalidResponse());
        when(broker.getPortfolio("02")).thenReturn(new Portfolio(BigDecimal.TEN, null, null, null, List.of(), List.of()));
        assertEquals(1, service.captureOpenAccounts());
        verify(snapshots).save("02", new Snapshot(now, BigDecimal.TEN));
        verifyNoMoreInteractions(snapshots);
    }

    @Test
    void stopsOnRateLimit() {
        when(broker.getAccounts()).thenReturn(List.of(first, second));
        when(broker.getPortfolio("01")).thenThrow(new BrokerException(BrokerException.Reason.LIMIT, "limit"));
        assertThrows(BrokerException.class, service::captureOpenAccounts);
        verify(broker, never()).getPortfolio("02");
        verifyNoInteractions(snapshots);
    }

    @Test
    void returnsHistoryWithinRequestedWindow() throws Exception {
        when(broker.getAccounts()).thenReturn(List.of(first));
        when(snapshots.findSince("01", now.minus(7, ChronoUnit.DAYS)))
                .thenReturn(List.of(new Snapshot(now, BigDecimal.TEN)));
        mvc.perform(get("/api/accounts/01/history?days=7"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].totalRub").value(10))
                .andExpect(jsonPath("$[0].capturedAt").value(now.toString()));
    }

    @Test
    void rejectsUnknownAccountsAndInvalidPeriods() throws Exception {
        mvc.perform(get("/api/accounts/01/history?days=366")).andExpect(status().isBadRequest());
        verifyNoInteractions(broker);
        mvc.perform(get("/api/accounts/01/history")).andExpect(status().isNotFound());
        verifyNoInteractions(snapshots);
    }
}
