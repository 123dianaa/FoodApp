package pl.pwr.foodapp.product.openfoodfacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
record OffProductDto(
        String code,
        @JsonProperty("product_name") String productName,
        String brands,
        @JsonProperty("image_front_small_url") String imageUrl,
        OffNutrimentsDto nutriments) {

    boolean isUsable() {
        return hasText(code) && hasText(productName);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
