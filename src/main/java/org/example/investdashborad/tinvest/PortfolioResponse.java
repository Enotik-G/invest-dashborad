package org.example.investdashborad.tinvest;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioResponse(
        Money totalAmountPortfolio, Quotation expectedYield, Money dailyYield,
        Quotation dailyYieldRelative, List<Position> positions,
        Money totalAmountShares, Money totalAmountBonds, Money totalAmountEtf,
        Money totalAmountCurrencies, Money totalAmountFutures, Money totalAmountOptions,
        Money totalAmountSp, Money totalAmountDfa) {

    public record Position(String ticker, String figi, String instrumentUid, String instrumentType,
                           Quotation quantity, Money currentPrice, Money averagePositionPrice,
                           Quotation expectedYield, Money dailyYield) {}

    public record Money(String currency, Long units, Integer nano) {
        public BigDecimal value() {
            return new Quotation(units, nano).value();
        }
    }

    public record Quotation(Long units, Integer nano) {
        public BigDecimal value() {
            return BigDecimal.valueOf(units == null ? 0 : units)
                    .add(BigDecimal.valueOf(nano == null ? 0 : nano, 9));
        }
    }
}
