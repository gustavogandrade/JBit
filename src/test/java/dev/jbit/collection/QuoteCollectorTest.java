package dev.jbit.collection;

import dev.jbit.quote.Coin;
import dev.jbit.quote.QuoteRepository;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteCollectorTest {
    @Mock CoinGeckoClient client;
    @Mock QuoteRepository repository;
    @InjectMocks QuoteCollector collector;

    @Test
    void savesFetchedPrices() {
        when(client.fetchPrices()).thenReturn(Map.of(Coin.BTC, BigDecimal.TEN));
        collector.collect();
        verify(repository).saveAll(any());
    }

    @Test
    void retriesOnNextScheduledCallAfterFailure() {
        when(client.fetchPrices()).thenThrow(new IllegalStateException("unavailable"))
                .thenReturn(Map.of(Coin.ETH, BigDecimal.ONE));
        collector.collect();
        verifyNoInteractions(repository);
        collector.collect();
        verify(repository).saveAll(any());
    }
}
