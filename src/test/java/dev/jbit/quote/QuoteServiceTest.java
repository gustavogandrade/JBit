package dev.jbit.quote;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {
    @Mock QuoteRepository repository;
    @InjectMocks QuoteService service;
    private final Instant time = Instant.parse("2025-01-01T12:00:00Z");

    @Test
    void returnsLatestQuoteIgnoringSymbolCase() {
        when(repository.findFirstBySymbolOrderByCollectedAtDescIdDesc(Coin.BTC))
                .thenReturn(Optional.of(new Quote(Coin.BTC, new BigDecimal("95000.25"), time)));
        assertThat(service.latest("btc")).isEqualTo(new QuoteResponse(Coin.BTC, "USD", new BigDecimal("95000.25"), time));
    }

    @Test
    void rejectsUnknownOrUnavailableQuotes() {
        assertThatThrownBy(() -> service.latest("DOGE")).isInstanceOf(QuoteNotFoundException.class);
        when(repository.findFirstBySymbolOrderByCollectedAtDescIdDesc(Coin.ETH)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.latest("ETH")).isInstanceOf(QuoteNotFoundException.class);
    }

    @Test
    void historyDefaultsToPreviousDayAndRejectsReversedPeriod() {
        when(repository.findBySymbolAndCollectedAtBetweenOrderByCollectedAtAscIdAsc(Coin.SOL, time.minusSeconds(86400), time))
                .thenReturn(List.of(new Quote(Coin.SOL, new BigDecimal("120"), time)));
        assertThat(service.history("SOL", null, time)).hasSize(1);
        assertThatThrownBy(() -> service.history("SOL", time.plusSeconds(1), time))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
