package org.example.investdashborad.tinvest;

import org.example.investdashborad.application.BrokerException;
import org.example.investdashborad.domain.Portfolio;
import org.example.investdashborad.domain.Portfolio.*;
import org.example.investdashborad.tinvest.PortfolioResponse.Money;
import org.example.investdashborad.tinvest.PortfolioResponse.Quotation;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class PortfolioMapper {
    private PortfolioMapper() {}

    private static Amount amount(Money money) {
        return money == null ? null : new Amount(money.value(), money.currency());
    }

    private static Asset asset(PortfolioResponse.Position p) {
        if (p == null) {
            throw BrokerException.invalidResponse();
        }
        return new Asset(p.ticker(), p.figi(), p.instrumentUid(), p.instrumentType(),
                decimal(p.quantity()), amount(p.currentPrice()), amount(p.averagePositionPrice()),
                decimal(p.expectedYield()), amount(p.dailyYield()));
    }

    static Portfolio from(PortfolioResponse response) {
        var amount = response.totalAmountPortfolio();
        if (amount == null || !"rub".equalsIgnoreCase(amount.currency()) || response.positions() == null) {
            throw BrokerException.invalidResponse();
        }
        var total = amount.value();
        var allocation = new ArrayList<Allocation>();
        add(allocation, "share", response.totalAmountShares(), total);
        add(allocation, "bond", response.totalAmountBonds(), total);
        add(allocation, "etf", response.totalAmountEtf(), total);
        add(allocation, "currency", response.totalAmountCurrencies(), total);
        add(allocation, "futures", response.totalAmountFutures(), total);
        add(allocation, "option", response.totalAmountOptions(), total);
        add(allocation, "structuredProduct", response.totalAmountSp(), total);
        add(allocation, "dfa", response.totalAmountDfa(), total);

        return new Portfolio(total, decimal(response.expectedYield()), amount(response.dailyYield()),
                decimal(response.dailyYieldRelative()), allocation,
                response.positions().stream().map(PortfolioMapper::asset).toList());
    }

    private static BigDecimal decimal(Quotation value) {
        return value == null ? null : value.value();
    }

    private static void add(List<Allocation> result, String type, Money money, BigDecimal total) {
        if (money == null || money.value().signum() == 0) {
            return;
        }
        if (!"rub".equalsIgnoreCase(money.currency())) {
            throw BrokerException.invalidResponse();
        }
        result.add(Allocation.of(type, money.value(), total));
    }
}
