package dev.jbit.quote;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class QuoteControllerTest {
    private final QuoteService service = mock(QuoteService.class);
    private final org.springframework.test.web.servlet.MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new QuoteController(service)).setControllerAdvice(new QuoteExceptionHandler()).build();

    @Test
    void returnsQuoteAsJson() throws Exception {
        when(service.latest("BTC")).thenReturn(new QuoteResponse(Coin.BTC, "USD", BigDecimal.TEN,
                Instant.parse("2025-01-01T00:00:00Z")));
        mvc.perform(get("/api/v1/quotes/BTC")).andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("BTC"))
                .andExpect(jsonPath("$.currency").value("USD"));
    }

    @Test
    void returnsNotFoundAndBadRequest() throws Exception {
        when(service.latest("XXX")).thenThrow(new QuoteNotFoundException("Moeda desconhecida"));
        mvc.perform(get("/api/v1/quotes/XXX")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/quotes/BTC/history").param("from", "invalid"))
                .andExpect(status().isBadRequest());
    }
}
