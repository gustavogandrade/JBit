package dev.jbit.quote;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class QuoteService {
    private final QuoteRepository repository;

    public QuoteService(QuoteRepository repository) { this.repository = repository; }

    public QuoteResponse latest(String symbol) {
        Coin coin = Coin.parse(symbol);
        return repository.findFirstBySymbolOrderByCollectedAtDescIdDesc(coin)
                .map(QuoteResponse::from)
                .orElseThrow(() -> new QuoteNotFoundException("Nenhuma cotação disponível para " + coin));
    }

    public List<QuoteResponse> history(String symbol, Instant from, Instant to) {
        Coin coin = Coin.parse(symbol);
        Instant end = to == null ? Instant.now() : to;
        Instant start = from == null ? end.minus(24, ChronoUnit.HOURS) : from;
        if (start.isAfter(end)) throw new IllegalArgumentException("from deve ser anterior ou igual a to");
        return repository.findBySymbolAndCollectedAtBetweenOrderByCollectedAtAscIdAsc(coin, start, end)
                .stream().map(QuoteResponse::from).toList();
    }
}
