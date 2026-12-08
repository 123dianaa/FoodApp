package pl.pwr.foodapp.product.domain;

import org.junit.jupiter.api.Test;
import pl.pwr.foodapp.nutrition.MacroNutrients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductTest {

    @Test
    void macrosForGramsScalesFromHundredGrams() {
        Product oats = new Product("123", "Oats", "Brand", null, MacroNutrients.of(380, 13, 7, 60));

        assertEquals(MacroNutrients.of(190, 6.5, 3.5, 30), oats.macrosForGrams(50));
    }

    @Test
    void rejectsBlankBarcodeAndName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(" ", "Oats", null, null, MacroNutrients.ZERO));
        assertThrows(IllegalArgumentException.class,
                () -> new Product("123", "", null, null, MacroNutrients.ZERO));
    }
}
