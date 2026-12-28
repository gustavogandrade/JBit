package dev.jbit.collection;

import dev.jbit.quote.Quote;
import dev.jbit.quote.QuoteRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "jbit.collection.enabled", havingValue = "true", matchIfMissing = true)
public class QuoteCollector {
    private static final Logger log = LoggerFactory.getLogger(QuoteCollector.class);
    private final CoinGeckoClient client;
    private final QuoteRepository repository;

    public QuoteCollector(CoinGeckoClient client, QuoteRepository repository) {
        this.client = client;
        this.repository = repository;
    }

    @Scheduled(fixedDelayString = "${jbit.collection.delay-ms:300000}")
    public void collect() {
        try {
            var prices = client.fetchPrices();
            Instant collectedAt = Instant.now();
            var quotes = prices.entrySet().stream()
                    .map(entry -> new Quote(entry.getKey(), entry.getValue(), collectedAt)).toList();
            repository.saveAll(quotes);
            log.info("Coleta concluída para {} moedas", quotes.size());
        } catch (RuntimeException ex) {
            log.warn("Falha na coleta de cotações; nova tentativa na próxima execução", ex);
        }
    }
}
