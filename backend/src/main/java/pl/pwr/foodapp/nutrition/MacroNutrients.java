package pl.pwr.foodapp.nutrition;

import jakarta.persistence.Embeddable;

@Embeddable
public record MacroNutrients(double kcal, double protein, double fat, double carbs) {

    public static final MacroNutrients ZERO = new MacroNutrients(0, 0, 0, 0);

    public MacroNutrients {
        requireNonNegative(kcal, "kcal");
        requireNonNegative(protein, "protein");
        requireNonNegative(fat, "fat");
        requireNonNegative(carbs, "carbs");
    }

    public static MacroNutrients of(double kcal, double protein, double fat, double carbs) {
        return new MacroNutrients(kcal, protein, fat, carbs);
    }

    public MacroNutrients plus(MacroNutrients other) {
        return new MacroNutrients(
                kcal + other.kcal,
                protein + other.protein,
                fat + other.fat,
                carbs + other.carbs);
    }

    public MacroNutrients scale(double factor) {
        return new MacroNutrients(kcal * factor, protein * factor, fat * factor, carbs * factor);
    }

    public MacroNutrients deficitTo(MacroNutrients target) {
        return new MacroNutrients(
                missing(target.kcal, kcal),
                missing(target.protein, protein),
                missing(target.fat, fat),
                missing(target.carbs, carbs));
    }

    private static double missing(double target, double consumed) {
        return Math.max(0, target - consumed);
    }

    private static void requireNonNegative(double value, String name) {
        if (Double.isNaN(value) || value < 0) {
            throw new IllegalArgumentException(name + " must not be negative: " + value);
        }
    }
}
