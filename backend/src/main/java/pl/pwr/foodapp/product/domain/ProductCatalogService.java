package pl.pwr.foodapp.product.domain;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductCatalogService {

    private final ProductRepository products;
    private final FoodDataProvider foodData;

    public ProductCatalogService(ProductRepository products, FoodDataProvider foodData) {
        this.products = products;
        this.foodData = foodData;
    }

    public List<Product> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String term = query.trim();
        return isBarcode(term) ? searchByBarcode(term) : foodData.findByName(term);
    }

    public Product save(Product product) {
        if (products.existsByBarcode(product.getBarcode())) {
            throw new DuplicateBarcodeException(product.getBarcode());
        }
        return products.save(product);
    }

    public List<Product> findAll() {
        return products.findAll();
    }

    public void delete(String id) {
        if (!products.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        products.deleteById(id);
    }

    private List<Product> searchByBarcode(String barcode) {
        return foodData.findByBarcode(barcode).map(List::of).orElseGet(List::of);
    }

    private static boolean isBarcode(String term) {
        return term.chars().allMatch(Character::isDigit);
    }
}
