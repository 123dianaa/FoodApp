package pl.pwr.foodapp.product.openfoodfacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
record OffProductResponse(OffProductDto product) {
}
