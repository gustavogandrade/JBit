package dev.jbit.quote;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "jbit.collection.enabled=false")
@EnabledIfEnvironmentVariable(named = "JBIT_INTEGRATION_TESTS", matches = "true")
@Transactional
class PostgresIntegrationTest {
    @Autowired QuoteRepository repository;
    @Autowired QuoteService service;

    @Test
    void persistsAndQueriesQuotes() {
        Instant first = Instant.parse("2025-01-01T00:00:00Z");
        repository.save(new Quote(Coin.BTC, new BigDecimal("90000.25"), first));
        repository.save(new Quote(Coin.BTC, new BigDecimal("91000.50"), first.plusSeconds(300)));
        repository.flush();
        assertThat(service.history("BTC", first, first.plusSeconds(300))).hasSize(2);
        assertThat(service.latest("BTC").price()).isEqualByComparingTo("91000.50");
    }
}
