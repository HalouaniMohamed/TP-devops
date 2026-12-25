package uk.co.danielbryant.djshopping.productcatalogue;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import io.dropwizard.testing.ConfigOverride;
import io.dropwizard.testing.junit5.DropwizardAppExtension;
import io.dropwizard.testing.junit5.DropwizardExtensionsSupport;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import uk.co.danielbryant.djshopping.productcatalogue.configuration.ProductServiceConfiguration;
import uk.co.danielbryant.djshopping.productcatalogue.model.Product;

/** Starts the real application with its real configuration file, on free ports. */
@ExtendWith(DropwizardExtensionsSupport.class)
class ProductApiTest {

    private static final DropwizardAppExtension<ProductServiceConfiguration> APP = new DropwizardAppExtension<>(
            ProductServiceApplication.class, "product-catalogue.yml",
            ConfigOverride.config("server.applicationConnectors[0].port", "0"),
            ConfigOverride.config("server.adminConnectors[0].port", "0"));

    @Test
    void listsAllProductsInOrder() {
        List<Product> products = get(APP.getLocalPort(), "/products").readEntity(new GenericType<>() { });

        assertThat(products).extracting(Product::id).containsExactly("1", "2", "3", "4", "5");
    }

    @Test
    void pricesAreExact() {
        Product widget = get(APP.getLocalPort(), "/products/1").readEntity(Product.class);

        assertThat(widget.price()).isEqualTo(new BigDecimal("1.20"));
    }

    @Test
    void unknownProductGives404() {
        assertThat(get(APP.getLocalPort(), "/products/does-not-exist").getStatus()).isEqualTo(404);
    }

    @Test
    void healthCheckIsOnTheAdminPort() {
        assertThat(get(APP.getAdminPort(), "/healthcheck").getStatus()).isEqualTo(200);
    }

    private static Response get(int port, String path) {
        return APP.client().target("http://localhost:" + port + path).request().get();
    }
}
