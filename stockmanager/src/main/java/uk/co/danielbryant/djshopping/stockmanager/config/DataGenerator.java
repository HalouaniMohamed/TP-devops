package uk.co.danielbryant.djshopping.stockmanager.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import uk.co.danielbryant.djshopping.stockmanager.model.Stock;
import uk.co.danielbryant.djshopping.stockmanager.repositories.StockRepository;

/**
 * Fills the in-memory database with demonstration data.
 * Spring Boot reports "ready" only after every ApplicationRunner has finished.
 */
@Component
public class DataGenerator implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(DataGenerator.class);

    private final StockRepository stockRepository;

    public DataGenerator(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        stockRepository.saveAll(List.of(
                new Stock("1", "12345678", 5),
                new Stock("2", "34567890", 2),
                new Stock("3", "54326745", 999),
                new Stock("4", "93847614", 0),
                new Stock("5", "11856388", 1)));
        LOGGER.info("Demonstration data loaded: {} stocks", stockRepository.count());
    }
}
