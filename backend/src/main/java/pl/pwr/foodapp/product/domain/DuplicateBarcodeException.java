package pl.pwr.foodapp.product.domain;

public class DuplicateBarcodeException extends RuntimeException {

    public DuplicateBarcodeException(String barcode) {
        super("Product with barcode " + barcode + " is already saved");
    }
}
