package pl.pwr.foodapp.product.openfoodfacts;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import pl.pwr.foodapp.product.domain.FoodDataProvider;
import pl.pwr.foodapp.product.domain.FoodDataUnavailableException;
import pl.pwr.foodapp.product.domain.Product;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class OpenFoodFactsClient implements FoodDataProvider {

    private static final String USER_AGENT = "FoodApp/0.1 (university project)";
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final int PAGE_SIZE = 20;
    private static final String FIELDS = "code,product_name,brands,image_front_small_url,nutriments";
    private static final String SEARCH_URI =
            "/cgi/search.pl?search_terms={query}&search_simple=1&action=process&json=1"
                    + "&page_size={pageSize}&fields={fields}";
    private static final String BARCODE_URI = "/api/v2/product/{barcode}?fields={fields}";

    private final RestClient http;

    public OpenFoodFactsClient(RestClient.Builder builder,
                               @Value("${openfoodfacts.base-url}") String baseUrl) {
        this.http = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.USER_AGENT, USER_AGENT)
                .requestFactory(requestFactoryWithTimeout())
                .build();
    }

    @Override
    public List<Product> findByName(String query) {
        OffSearchResponse response = fetchSearch(query);
        if (response == null || response.products() == null) {
            return List.of();
        }
        return response.products().stream()
                .filter(OffProductDto::isUsable)
                .map(this::toProduct)
                .toList();
    }

    @Override
    public Optional<Product> findByBarcode(String barcode) {
        return Optional.ofNullable(fetchByBarcode(barcode))
                .map(OffProductResponse::product)
                .filter(OffProductDto::isUsable)
                .map(this::toProduct);
    }

    private OffSearchResponse fetchSearch(String query) {
        try {
            return http.get()
                    .uri(SEARCH_URI, query, PAGE_SIZE, FIELDS)
                    .retrieve()
                    .body(OffSearchResponse.class);
        } catch (RestClientException e) {
            throw new FoodDataUnavailableException(e);
        }
    }

    private OffProductResponse fetchByBarcode(String barcode) {
        try {
            return http.get()
                    .uri(BARCODE_URI, barcode, FIELDS)
                    .retrieve()
                    .body(OffProductResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        } catch (RestClientException e) {
            throw new FoodDataUnavailableException(e);
        }
    }

    private Product toProduct(OffProductDto json) {
        OffNutrimentsDto nutriments = json.nutriments();
        if (nutriments == null || !nutriments.isComplete()) {
            return Product.withoutNutritionData(json.code(), json.productName(), json.brands(), json.imageUrl());
        }
        return new Product(json.code(), json.productName(), json.brands(), json.imageUrl(), nutriments.toMacros());
    }

    private static SimpleClientHttpRequestFactory requestFactoryWithTimeout() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(TIMEOUT);
        factory.setReadTimeout(TIMEOUT);
        return factory;
    }
}
