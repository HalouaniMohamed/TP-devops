package uk.co.danielbryant.djshopping.productcatalogue.resources;

import java.util.List;

import com.codahale.metrics.annotation.Timed;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import uk.co.danielbryant.djshopping.productcatalogue.model.Product;
import uk.co.danielbryant.djshopping.productcatalogue.services.ProductService;

@Path("/products")
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource {

    private final ProductService productService;

    public ProductResource(ProductService productService) {
        this.productService = productService;
    }

    @GET
    @Timed
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GET
    @Timed
    @Path("{id}")
    public Product getProduct(@PathParam("id") String id) {
        return productService.getProduct(id)
                .orElseThrow(() -> new NotFoundException("No product " + id));
    }
}
