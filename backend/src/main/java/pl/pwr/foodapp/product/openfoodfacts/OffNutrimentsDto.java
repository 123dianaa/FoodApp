package pl.pwr.foodapp.product.openfoodfacts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import pl.pwr.foodapp.nutrition.MacroNutrients;

import java.util.stream.Stream;

@JsonIgnoreProperties(ignoreUnknown = true)
record OffNutrimentsDto(
        @JsonProperty("energy-kcal_100g") Double kcal,
        @JsonProperty("proteins_100g") Double protein,
        @JsonProperty("fat_100g") Double fat,
        @JsonProperty("carbohydrates_100g") Double carbs) {

    boolean isComplete() {
        return Stream.of(kcal, protein, fat, carbs).allMatch(OffNutrimentsDto::isKnown);
    }

    MacroNutrients toMacros() {
        return MacroNutrients.of(kcal, protein, fat, carbs);
    }

    private static boolean isKnown(Double value) {
        return value != null && !value.isNaN() && value >= 0;
    }
}
