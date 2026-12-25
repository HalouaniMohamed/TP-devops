package uk.co.danielbryant.djshopping.shopfront.repo;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import uk.co.danielbryant.djshopping.shopfront.services.dto.ProductDTO;

/** Without the catalogue there is nothing to show, so an error here goes up to the caller. */
@Component
public class ProductRepo {

    private final RestClient client;

    public ProductRepo(RestClient.Builder builder, @Value("${productCatalogueUri}") String productCatalogueUri) {
        this.client = builder.baseUrl(productCatalogueUri).build();
    }

    public List<ProductDTO> getProducts() {
        return client.get().uri("/products").retrieve()
                .body(new ParameterizedTypeReference<>() { });
    }
}
