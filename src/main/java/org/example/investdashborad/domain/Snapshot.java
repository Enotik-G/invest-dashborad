package org.example.investdashborad.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Snapshot(Instant capturedAt, BigDecimal totalRub) {}
