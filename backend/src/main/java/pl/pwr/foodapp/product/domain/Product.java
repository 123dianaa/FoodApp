package pl.pwr.foodapp.product.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.ColumnDefault;
import pl.pwr.foodapp.nutrition.MacroNutrients;

import java.util.Objects;

@Entity
@Table(name = "products")
public class Product {

    private static final double REFERENCE_GRAMS = 100.0;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false, unique = true)
    private String barcode;

    @Column(nullable = false)
    private String name;

    private String brand;

    @Column(length = 1000)
    private String imageUrl;

    @Embedded
    private MacroNutrients macrosPer100g;

    @Column(nullable = false)
    @ColumnDefault("true")
    private boolean nutritionDataAvailable;

    protected Product() {
    }

    public Product(String barcode, String name, String brand, String imageUrl, MacroNutrients macrosPer100g) {
        this(barcode, name, brand, imageUrl, macrosPer100g, true);
    }

    public Product(String barcode, String name, String brand, String imageUrl,
                   MacroNutrients macrosPer100g, boolean nutritionDataAvailable) {
        this.barcode = requireText(barcode, "barcode");
        this.name = requireText(name, "name");
        this.brand = brand;
        this.imageUrl = imageUrl;
        this.macrosPer100g = Objects.requireNonNull(macrosPer100g, "macrosPer100g");
        this.nutritionDataAvailable = nutritionDataAvailable;
    }

    public static Product withoutNutritionData(String barcode, String name, String brand, String imageUrl) {
        return new Product(barcode, name, brand, imageUrl, MacroNutrients.ZERO, false);
    }

    public MacroNutrients macrosForGrams(double grams) {
        return macrosPer100g.scale(grams / REFERENCE_GRAMS);
    }

    public boolean hasNutritionData() {
        return nutritionDataAvailable;
    }

    public String getId() {
        return id;
    }

    public String getBarcode() {
        return barcode;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public MacroNutrients getMacrosPer100g() {
        return macrosPer100g;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
