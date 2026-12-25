package uk.co.danielbryant.djshopping.productcatalogue.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import uk.co.danielbryant.djshopping.productcatalogue.model.Product;

public class ProductService {

    // Prices are built from text: new BigDecimal(1.20) gives 1.1999999999999999555...
    private final List<Product> products = List.of(
            new Product("1", "Widget", "Premium ACME Widgets", new BigDecimal("1.20")),
            new Product("2", "Sprocket", "Grade B sprockets", new BigDecimal("4.10")),
            new Product("3", "Anvil", "Large Anvils", new BigDecimal("45.50")),
            new Product("4", "Cogs", "Grade Y cogs", new BigDecimal("1.80")),
            new Product("5", "Multitool", "Multitools", new BigDecimal("154.10")));

    public List<Product> getAllProducts() {
        return products;
    }

    public Optional<Product> getProduct(String id) {
        return products.stream()
                .filter(product -> product.id().equals(id))
                .findFirst();
    }
}
