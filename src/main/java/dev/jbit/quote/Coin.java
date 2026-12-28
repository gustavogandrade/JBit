package dev.jbit.quote;

import java.util.Arrays;
import java.util.Locale;

public enum Coin {
    BTC("bitcoin"), ETH("ethereum"), SOL("solana");

    private final String providerId;

    Coin(String providerId) { this.providerId = providerId; }
    public String providerId() { return providerId; }

    public static Coin parse(String symbol) {
        return Arrays.stream(values()).filter(c -> c.name().equals(symbol.toUpperCase(Locale.ROOT)))
                .findFirst().orElseThrow(() -> new QuoteNotFoundException("Moeda desconhecida: " + symbol));
    }
}
