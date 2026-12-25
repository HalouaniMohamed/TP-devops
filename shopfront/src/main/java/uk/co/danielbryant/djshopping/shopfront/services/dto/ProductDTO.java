package uk.co.danielbryant.djshopping.shopfront.services.dto;

import java.math.BigDecimal;

/** A product, as the productcatalogue service sends it. */
public record ProductDTO(String id, String name, String description, BigDecimal price) {
}
