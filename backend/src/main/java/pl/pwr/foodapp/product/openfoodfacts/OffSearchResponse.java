package pl.pwr.foodapp.product.openfoodfacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
record OffSearchResponse(List<OffProductDto> products) {
}
