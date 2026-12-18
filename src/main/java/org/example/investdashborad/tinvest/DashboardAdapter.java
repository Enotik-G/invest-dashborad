package org.example.investdashborad.tinvest;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.application.DashboardGateway;
import org.example.investdashborad.domain.Account;
import org.example.investdashborad.tinvest.PortfolioResponse.Money;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Component
class DashboardAdapter implements DashboardGateway {
    private static final List<String> TYPES = List.of("OPERATION_TYPE_INPUT", "OPERATION_TYPE_OUTPUT",
            "OPERATION_TYPE_INPUT_SWIFT", "OPERATION_TYPE_OUTPUT_SWIFT",
            "OPERATION_TYPE_INPUT_ACQUIRING", "OPERATION_TYPE_OUTPUT_ACQUIRING",
            "OPERATION_TYPE_INPUT_SECURITIES", "OPERATION_TYPE_OUTPUT_SECURITIES");
    private final TInvestClient client;

    DashboardAdapter(TInvestClient client) {
        this.client = client;
    }

    private record Positions(List<Money> money) {}
    private record Operation(Instant date, String type, Money payment) {}
    private record Page(List<Operation> items, Boolean hasNext, String nextCursor) {}
    private record Instrument(String name) {}
    private record Details(Instrument instrument) {}

    @Override
    public BigDecimal freeRub(String accountId) {
        var result = client.post("OperationsService/GetPositions", Map.of("accountId", accountId), Positions.class);
        if (result.money() == null) throw BrokerException.invalidResponse();
        return result.money().stream().filter(m -> "rub".equalsIgnoreCase(m.currency()))
                .map(Money::value).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public String instrumentName(String uid) {
        var result = client.post("InstrumentsService/GetInstrumentBy",
                Map.of("idType", "INSTRUMENT_ID_TYPE_UID", "id", uid), Details.class);
        if (result.instrument() == null || result.instrument().name() == null) throw BrokerException.invalidResponse();
        return result.instrument().name();
    }

    @Override
    public List<Flow> cashFlows(Account account) {
        if (account.openedDate() == null) throw BrokerException.invalidResponse();
        var request = new HashMap<String, Object>();
        request.put("accountId", account.id());
        request.put("from", account.openedDate().toString());
        request.put("to", Instant.now().toString());
        request.put("state", "OPERATION_STATE_EXECUTED");
        request.put("operationTypes", TYPES);
        request.put("limit", 1000);
        var flows = new ArrayList<Flow>();
        var seen = new HashSet<String>();
        while (true) {
            var page = client.post("OperationsService/GetOperationsByCursor", request, Page.class);
            if (page.items() == null) throw BrokerException.invalidResponse();
            for (var item : page.items()) {
                if (item.date() == null || item.type() == null || !TYPES.contains(item.type())
                        || item.type().endsWith("SECURITIES") || item.payment() == null
                        || !"rub".equalsIgnoreCase(item.payment().currency())) {
                    throw new BrokerException(BrokerException.Reason.UPSTREAM,
                            "Нельзя определить вложения только по рублёвым переводам");
                }
                var amount = item.payment().value().abs();
                flows.add(new Flow(item.date(), item.type().contains("OUTPUT") ? amount.negate() : amount));
            }
            if (!Boolean.TRUE.equals(page.hasNext())) return flows;
            if (page.nextCursor() == null || page.nextCursor().isBlank() || !seen.add(page.nextCursor())) {
                throw BrokerException.invalidResponse();
            }
            request.put("cursor", page.nextCursor());
        }
    }
}
