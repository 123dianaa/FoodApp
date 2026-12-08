package pl.pwr.foodapp.nutrition;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MacroNutrientsTest {

    private static final double DELTA = 1e-9;

    @Test
    void plusAddsEachNutrient() {
        MacroNutrients sum = MacroNutrients.of(100, 10, 5, 20).plus(MacroNutrients.of(50, 2.5, 1, 4));

        assertEquals(MacroNutrients.of(150, 12.5, 6, 24), sum);
    }

    @Test
    void plusZeroReturnsEqualValue() {
        MacroNutrients macros = MacroNutrients.of(100, 10, 5, 20);

        assertEquals(macros, macros.plus(MacroNutrients.ZERO));
    }

    @Test
    void scaleMultipliesEachNutrient() {
        MacroNutrients scaled = MacroNutrients.of(200, 10, 4, 30).scale(1.5);

        assertEquals(300, scaled.kcal(), DELTA);
        assertEquals(15, scaled.protein(), DELTA);
        assertEquals(6, scaled.fat(), DELTA);
        assertEquals(45, scaled.carbs(), DELTA);
    }

    @Test
    void scaleDoesNotModifyOriginal() {
        MacroNutrients original = MacroNutrients.of(200, 10, 4, 30);

        original.scale(3);

        assertEquals(MacroNutrients.of(200, 10, 4, 30), original);
    }

    @Test
    void deficitToReturnsWhatIsMissingToReachTarget() {
        MacroNutrients consumed = MacroNutrients.of(1500, 80, 50, 150);
        MacroNutrients target = MacroNutrients.of(2000, 120, 70, 250);

        assertEquals(MacroNutrients.of(500, 40, 20, 100), consumed.deficitTo(target));
    }

    @Test
    void deficitToClampsExceededNutrientsToZero() {
        MacroNutrients consumed = MacroNutrients.of(2500, 80, 90, 250);
        MacroNutrients target = MacroNutrients.of(2000, 120, 70, 250);

        assertEquals(MacroNutrients.of(0, 40, 0, 0), consumed.deficitTo(target));
    }

    @Test
    void rejectsNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> MacroNutrients.of(-1, 0, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> MacroNutrients.of(0, -1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> MacroNutrients.of(0, 0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> MacroNutrients.of(0, 0, 0, -1));
    }

    @Test
    void rejectsNegativeScaleFactor() {
        assertThrows(IllegalArgumentException.class, () -> MacroNutrients.of(100, 10, 5, 20).scale(-1));
    }
}
