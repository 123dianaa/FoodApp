package pl.pwr.foodapp.product.domain;

public class FoodDataUnavailableException extends RuntimeException {

    public FoodDataUnavailableException(Throwable cause) {
        super("Food data provider is unavailable, try again later", cause);
    }
}
