package uk.co.danielbryant.djshopping.stockmanager.repositories;

import org.springframework.data.repository.ListCrudRepository;

import uk.co.danielbryant.djshopping.stockmanager.model.Stock;

public interface StockRepository extends ListCrudRepository<Stock, String> {
}
