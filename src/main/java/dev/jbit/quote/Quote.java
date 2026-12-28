package dev.jbit.quote;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "quotes")
public class Quote {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10)
    private Coin symbol;
    @Column(nullable = false, precision = 30, scale = 12)
    private BigDecimal price;
    @Column(name = "collected_at", nullable = false)
    private Instant collectedAt;

    protected Quote() {}

    public Quote(Coin symbol, BigDecimal price, Instant collectedAt) {
        this.symbol = symbol;
        this.price = price;
        this.collectedAt = collectedAt;
    }

    public Coin getSymbol() { return symbol; }
    public BigDecimal getPrice() { return price; }
    public Instant getCollectedAt() { return collectedAt; }
}
