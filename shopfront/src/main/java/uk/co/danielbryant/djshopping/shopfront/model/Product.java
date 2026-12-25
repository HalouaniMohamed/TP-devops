package uk.co.danielbryant.djshopping.shopfront.model;

import java.math.BigDecimal;

/**
 * A product as the shop shows it.
 * {@code sku} and {@code amountAvailable} are null when the stock level is not known.
 */
public record Product(String id, String sku, String name, String description, BigDecimal price,
                      Integer amountAvailable) {
}
