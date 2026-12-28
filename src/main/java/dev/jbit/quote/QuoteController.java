package dev.jbit.quote;

import java.time.Instant;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {
    private final QuoteService service;

    public QuoteController(QuoteService service) { this.service = service; }

    @GetMapping("/{symbol}")
    public QuoteResponse latest(@PathVariable String symbol) { return service.latest(symbol); }

    @GetMapping("/{symbol}/history")
    public List<QuoteResponse> history(@PathVariable String symbol,
            @RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
        return service.history(symbol, from, to);
    }
}
