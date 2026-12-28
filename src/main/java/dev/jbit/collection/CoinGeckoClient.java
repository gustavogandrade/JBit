package dev.jbit.collection;

import dev.jbit.quote.Coin;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CoinGeckoClient {
    private final RestClient client;

    public CoinGeckoClient(@Value("${jbit.coingecko.base-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
    }

    public Map<Coin, BigDecimal> fetchPrices() {
        String ids = Arrays.stream(Coin.values()).map(Coin::providerId).collect(Collectors.joining(","));
        Map<String, Map<String, BigDecimal>> result = client.get()
                .uri(uri -> uri.path("/simple/price").queryParam("ids", ids)
                        .queryParam("vs_currencies", "usd").build())
                .retrieve().body(new ParameterizedTypeReference<>() {});
        var prices = new EnumMap<Coin, BigDecimal>(Coin.class);
        for (Coin coin : Coin.values()) {
            BigDecimal price = result == null || result.get(coin.providerId()) == null
                    ? null : result.get(coin.providerId()).get("usd");
            if (price == null || price.signum() <= 0) {
                throw new IllegalStateException("Cotação USD inválida para " + coin);
            }
            prices.put(coin, price);
        }
        return prices;
    }
}
