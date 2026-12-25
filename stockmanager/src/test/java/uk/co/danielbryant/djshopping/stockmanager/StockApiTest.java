package uk.co.danielbryant.djshopping.stockmanager;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class StockApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsAllStocks() throws Exception {
        mvc.perform(get("/stocks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }

    @Test
    void returnsOneStock() throws Exception {
        mvc.perform(get("/stocks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sku").value("12345678"))
                .andExpect(jsonPath("$.amountAvailable").value(5));
    }

    @Test
    void unknownProductGives404() throws Exception {
        mvc.perform(get("/stocks/does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reportsReady() throws Exception {
        mvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
