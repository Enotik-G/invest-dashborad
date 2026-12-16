package org.example.investdashborad;

import org.example.investdashborad.tinvest.BrokerException;
import org.example.investdashborad.tinvest.PortfolioResponse;
import org.example.investdashborad.tinvest.PortfolioResponse.Money;
import org.example.investdashborad.tinvest.PortfolioResponse.Quotation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public record Portfolio(BigDecimal totalRub, BigDecimal yieldPercent, Amount dailyYield,
                        BigDecimal dailyYieldPercent, List<Allocation> allocation, List<Asset> positions) {

    public record Amount(BigDecimal value, String currency) {
        static Amount from(Money money) {
            return money == null ? null : new Amount(money.value(), money.currency());
        }
    }

    public record Allocation(String type, BigDecimal valueRub, BigDecimal weightPercent) {}

    public record Asset(String ticker, String figi, String instrumentUid, String type,
                        BigDecimal quantity, Amount currentPrice, Amount averagePrice,
                        BigDecimal expectedYield, Amount dailyYield) {
        static Asset from(PortfolioResponse.Position p) {
            return new Asset(p.ticker(), p.figi(), p.instrumentUid(), p.instrumentType(),
                    decimal(p.quantity()), Amount.from(p.currentPrice()), Amount.from(p.averagePositionPrice()),
                    decimal(p.expectedYield()), Amount.from(p.dailyYield()));
        }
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

        return new Portfolio(total, decimal(response.expectedYield()), Amount.from(response.dailyYield()),
                decimal(response.dailyYieldRelative()), allocation,
                response.positions().stream().map(Asset::from).toList());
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
        var weight = total.signum() == 0 ? null
                : money.value().movePointRight(2).divide(total, 2, RoundingMode.HALF_UP);
        result.add(new Allocation(type, money.value(), weight));
    }
}
