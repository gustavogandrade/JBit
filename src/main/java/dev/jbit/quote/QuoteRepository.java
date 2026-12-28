package dev.jbit.quote;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuoteRepository extends JpaRepository<Quote, Long> {
    Optional<Quote> findFirstBySymbolOrderByCollectedAtDescIdDesc(Coin symbol);
    List<Quote> findBySymbolAndCollectedAtBetweenOrderByCollectedAtAscIdAsc(Coin symbol, Instant from, Instant to);
}
