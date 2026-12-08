package pl.pwr.foodapp.product.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.pwr.foodapp.nutrition.MacroNutrients;
import pl.pwr.foodapp.product.domain.Product;

public record ProductRequest(
        @NotBlank String barcode,
        @NotBlank String name,
        String brand,
        String imageUrl,
        @NotNull MacroNutrients macrosPer100g,
        Boolean hasNutritionData) {

    Product toProduct() {
        if (Boolean.FALSE.equals(hasNutritionData)) {
            return Product.withoutNutritionData(barcode, name, brand, imageUrl);
        }
        return new Product(barcode, name, brand, imageUrl, macrosPer100g);
    }
}
