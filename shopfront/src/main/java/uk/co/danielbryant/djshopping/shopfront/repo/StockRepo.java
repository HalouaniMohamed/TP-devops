package uk.co.danielbryant.djshopping.shopfront.repo;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import uk.co.danielbryant.djshopping.shopfront.services.dto.StockDTO;

/** The shop can live without stock levels, so an error here gives an empty result. */
@Component
public class StockRepo {

    private static final Logger LOGGER = LoggerFactory.getLogger(StockRepo.class);

    private final RestClient client;
    private final CircuitBreaker circuitBreaker;

    public StockRepo(RestClient.Builder builder, @Value("${stockManagerUri}") String stockManagerUri,
                     CircuitBreakerFactory<?, ?> circuitBreakerFactory) {
        this.client = builder.baseUrl(stockManagerUri).build();
        this.circuitBreaker = circuitBreakerFactory.create("stockmanager");
    }

    public Map<String, StockDTO> getStocksByProductId() {
        return circuitBreaker.run(this::fetchStocks, error -> {
            LOGGER.warn("Stock levels are not available: {}", error.toString());
            return Map.of();
        });
    }

    private Map<String, StockDTO> fetchStocks() {
        List<StockDTO> stocks = client.get().uri("/stocks").retrieve()
                .body(new ParameterizedTypeReference<>() { });
        return stocks.stream().collect(Collectors.toMap(StockDTO::productId, Function.identity()));
    }
}
