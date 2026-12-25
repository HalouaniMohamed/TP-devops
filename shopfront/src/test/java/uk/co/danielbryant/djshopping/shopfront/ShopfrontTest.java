package uk.co.danielbryant.djshopping.shopfront;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

/** Runs the shop against two small fake services, and breaks them one at a time. */
@SpringBootTest(properties = "spring.http.clients.read-timeout=300ms")
@AutoConfigureMockMvc
class ShopfrontTest {

    private static final FakeService CATALOGUE = new FakeService("""
            [{"id":"1","name":"Widget","description":"Premium ACME Widgets","price":1.20},
             {"id":"2","name":"Sprocket","description":"Grade B sprockets","price":4.10}]""");
    private static final FakeService STOCK = new FakeService("""
            [{"productId":"1","sku":"12345678","amountAvailable":5}]""");

    @Autowired
    private MockMvc mvc;
    @Autowired
    private CircuitBreakerRegistry circuitBreakers;

    @DynamicPropertySource
    static void useFakeServices(DynamicPropertyRegistry registry) {
        registry.add("productCatalogueUri", CATALOGUE::url);
        registry.add("stockManagerUri", STOCK::url);
    }

    @BeforeEach
    void repairServices() {
        CATALOGUE.repair();
        STOCK.repair();
        circuitBreakers.getAllCircuitBreakers().forEach(breaker -> breaker.reset());
    }

    @AfterAll
    static void stopFakeServices() {
        CATALOGUE.stop();
        STOCK.stop();
    }

    @Test
    void mergesProductsWithTheirStock() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Widget"))
                .andExpect(jsonPath("$[0].amountAvailable").value(5));
    }

    @Test
    void aProductWithoutStockLevelIsUnknownNotAvailable() throws Exception {
        mvc.perform(get("/products"))
                .andExpect(jsonPath("$[1].name").value("Sprocket"))
                .andExpect(jsonPath("$[1].amountAvailable").value(nullValue()));
    }

    @Test
    void stockServiceDown_thePageStillShowsTheProducts() throws Exception {
        STOCK.failWith500();

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Widget")))
                .andExpect(content().string(containsString("Unknown")));
    }

    @Test
    void stockServiceSlow_thePageDoesNotWaitForIt() throws Exception {
        STOCK.answerAfter(Duration.ofSeconds(3));

        Instant start = Instant.now();
        mvc.perform(get("/products")).andExpect(status().isOk());

        assertThat(Duration.between(start, Instant.now())).isLessThan(Duration.ofSeconds(2));
    }

    @Test
    void afterRepeatedFailuresTheStockServiceIsNotCalledAnyMore() throws Exception {
        STOCK.failWith500();

        for (int i = 0; i < 8; i++) {
            mvc.perform(get("/products")).andExpect(status().isOk());
        }

        // The circuit opens after 5 failed calls, so calls 6 to 8 never leave the shop.
        assertThat(STOCK.calls()).isEqualTo(5);
    }

    @Test
    void catalogueDown_gives503() throws Exception {
        CATALOGUE.failWith500();

        mvc.perform(get("/"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string(containsString("The shop is not available")));
        mvc.perform(get("/products"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("The product catalogue is not available"));
    }
}
