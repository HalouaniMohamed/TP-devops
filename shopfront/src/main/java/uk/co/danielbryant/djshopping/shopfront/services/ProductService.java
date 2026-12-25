package uk.co.danielbryant.djshopping.shopfront.services;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import uk.co.danielbryant.djshopping.shopfront.model.Product;
import uk.co.danielbryant.djshopping.shopfront.repo.ProductRepo;
import uk.co.danielbryant.djshopping.shopfront.repo.StockRepo;
import uk.co.danielbryant.djshopping.shopfront.services.dto.ProductDTO;
import uk.co.danielbryant.djshopping.shopfront.services.dto.StockDTO;

@Service
public class ProductService {

    private final ProductRepo productRepo;
    private final StockRepo stockRepo;

    public ProductService(ProductRepo productRepo, StockRepo stockRepo) {
        this.productRepo = productRepo;
        this.stockRepo = stockRepo;
    }

    public List<Product> getProducts() {
        List<ProductDTO> products = productRepo.getProducts();
        Map<String, StockDTO> stocks = stockRepo.getStocksByProductId();

        return products.stream()
                .map(product -> merge(product, stocks.get(product.id())))
                .toList();
    }

    private static Product merge(ProductDTO product, StockDTO stock) {
        return new Product(product.id(),
                stock == null ? null : stock.sku(),
                product.name(), product.description(), product.price(),
                stock == null ? null : stock.amountAvailable());
    }
}
