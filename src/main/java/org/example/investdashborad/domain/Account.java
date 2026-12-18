package org.example.investdashborad.domain;

import java.time.Instant;

public record Account(String id, String name, String type, Instant openedDate) {
    public Account(String id, String name, String type) {
        this(id, name, type, null);
    }
}
