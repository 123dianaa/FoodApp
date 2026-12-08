package pl.pwr.foodapp.common.web;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pl.pwr.foodapp.product.domain.DuplicateBarcodeException;
import pl.pwr.foodapp.product.domain.FoodDataUnavailableException;
import pl.pwr.foodapp.product.domain.ProductNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    public record ApiError(String message) {
    }

    @ExceptionHandler(DuplicateBarcodeException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleDuplicate(DuplicateBarcodeException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ApiError handleIntegrityViolation(DataIntegrityViolationException e) {
        return new ApiError("Product is already saved");
    }

    @ExceptionHandler(ProductNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError handleNotFound(ProductNotFoundException e) {
        return new ApiError(e.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiError handleInvalidRequest(Exception e) {
        return new ApiError("Invalid product data");
    }

    @ExceptionHandler(FoodDataUnavailableException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ApiError handleProviderFailure(FoodDataUnavailableException e) {
        return new ApiError(e.getMessage());
    }
}
