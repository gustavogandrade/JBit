package dev.jbit.quote;

import java.math.BigDecimal;
import java.time.Instant;

public record QuoteResponse(Coin symbol, String currency, BigDecimal price, Instant collectedAt) {
    public static QuoteResponse from(Quote quote) {
        return new QuoteResponse(quote.getSymbol(), "USD", quote.getPrice(), quote.getCollectedAt());
    }
}
