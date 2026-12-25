package uk.co.danielbryant.djshopping.shopfront.services.dto;

/** A stock level, as the stockmanager service sends it. */
public record StockDTO(String productId, String sku, int amountAvailable) {
}
