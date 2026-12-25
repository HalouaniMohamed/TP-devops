package uk.co.danielbryant.djshopping.productcatalogue;

import io.dropwizard.core.Application;
import io.dropwizard.core.setup.Environment;

import uk.co.danielbryant.djshopping.productcatalogue.configuration.ProductServiceConfiguration;
import uk.co.danielbryant.djshopping.productcatalogue.healthchecks.BasicHealthCheck;
import uk.co.danielbryant.djshopping.productcatalogue.resources.ProductResource;
import uk.co.danielbryant.djshopping.productcatalogue.services.ProductService;

public class ProductServiceApplication extends Application<ProductServiceConfiguration> {

    public static void main(String[] args) throws Exception {
        new ProductServiceApplication().run(args);
    }

    @Override
    public String getName() {
        return "product-list-service";
    }

    @Override
    public void run(ProductServiceConfiguration config, Environment environment) {
        environment.healthChecks().register("basic", new BasicHealthCheck(config.getVersion()));
        environment.jersey().register(new ProductResource(new ProductService()));
    }
}
