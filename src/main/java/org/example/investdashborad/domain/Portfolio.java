package org.example.investdashborad.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public record Portfolio(BigDecimal totalRub, BigDecimal yieldPercent, Amount dailyYield,
                        BigDecimal dailyYieldPercent, List<Allocation> allocation, List<Asset> positions) {
    public Portfolio {
        allocation = List.copyOf(allocation);
        positions = List.copyOf(positions);
    }

    public record Amount(BigDecimal value, String currency) {}

    public record Allocation(String type, BigDecimal valueRub, BigDecimal weightPercent) {
        public static Allocation of(String type, BigDecimal valueRub, BigDecimal totalRub) {
            var weight = totalRub.signum() == 0 ? null
                    : valueRub.movePointRight(2).divide(totalRub, 2, RoundingMode.HALF_UP);
            return new Allocation(type, valueRub, weight);
        }
    }

    public record Asset(String ticker, String figi, String instrumentUid, String type,
                        BigDecimal quantity, Amount currentPrice, Amount averagePrice,
                        BigDecimal expectedYield, Amount dailyYield) {}
}
