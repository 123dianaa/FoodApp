package pl.pwr.foodapp.product.api;

import pl.pwr.foodapp.nutrition.MacroNutrients;
import pl.pwr.foodapp.product.domain.Product;

public record ProductResponse(
        String id,
        String barcode,
        String name,
        String brand,
        String imageUrl,
        MacroNutrients macrosPer100g,
        boolean hasNutritionData) {

    static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getBarcode(),
                product.getName(),
                product.getBrand(),
                product.getImageUrl(),
                product.getMacrosPer100g(),
                product.hasNutritionData());
    }
}
