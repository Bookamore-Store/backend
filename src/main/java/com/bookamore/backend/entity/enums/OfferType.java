package com.bookamore.backend.entity.enums;

import java.util.EnumSet;
import java.util.Set;

public enum OfferType {
    SELL, EXCHANGE, SELL_EXCHANGE;

    public Set<OfferType> matchingStoredTypes() {
        return switch (this) {
            case SELL -> EnumSet.of(SELL, SELL_EXCHANGE);
            case EXCHANGE -> EnumSet.of(EXCHANGE, SELL_EXCHANGE);
            case SELL_EXCHANGE -> EnumSet.of(SELL, EXCHANGE, SELL_EXCHANGE);
        };
    }
}
