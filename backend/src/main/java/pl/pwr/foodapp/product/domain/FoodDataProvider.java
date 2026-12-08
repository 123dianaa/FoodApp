package pl.pwr.foodapp.product.domain;

import java.util.List;
import java.util.Optional;

public interface FoodDataProvider {

    List<Product> findByName(String query);

    Optional<Product> findByBarcode(String barcode);
}
