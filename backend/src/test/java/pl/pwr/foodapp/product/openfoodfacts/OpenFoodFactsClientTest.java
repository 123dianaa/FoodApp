package pl.pwr.foodapp.product.openfoodfacts;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import pl.pwr.foodapp.nutrition.MacroNutrients;
import pl.pwr.foodapp.product.domain.Product;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenFoodFactsClientTest {

    private static final String BARCODE = "5449000000996";

    private HttpServer openFoodFacts;
    private OpenFoodFactsClient client;

    @BeforeEach
    void startFakeOpenFoodFacts() throws IOException {
        openFoodFacts = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        openFoodFacts.start();
        String baseUrl = "http://localhost:" + openFoodFacts.getAddress().getPort();
        client = new OpenFoodFactsClient(RestClient.builder(), baseUrl);
    }

    @AfterEach
    void stopFakeOpenFoodFacts() {
        openFoodFacts.stop(0);
    }

    @Test
    void mapsCompleteNutrimentsAndKeepsRealZeros() {
        respondWith("/api/v2/product/" + BARCODE, """
                {"status": 1, "product": {"code": "5449000000996", "product_name": "Cola", "brands": "Brand",
                 "nutriments": {"energy-kcal_100g": 42, "proteins_100g": 0, "fat_100g": 0,
                                "carbohydrates_100g": 10.6}}}
                """);

        Product cola = client.findByBarcode(BARCODE).orElseThrow();

        assertTrue(cola.hasNutritionData());
        assertEquals(MacroNutrients.of(42, 0, 0, 10.6), cola.getMacrosPer100g());
    }

    @Test
    void marksProductWithoutNutrimentsAsHavingNoNutritionData() {
        respondWith("/api/v2/product/" + BARCODE, """
                {"status": 1, "product": {"code": "5449000000996", "product_name": "Mystery"}}
                """);

        Product mystery = client.findByBarcode(BARCODE).orElseThrow();

        assertFalse(mystery.hasNutritionData());
        assertEquals(MacroNutrients.ZERO, mystery.getMacrosPer100g());
    }

    @Test
    void marksProductWithEmptyNutrimentsAsHavingNoNutritionData() {
        respondWith("/api/v2/product/" + BARCODE, """
                {"status": 1, "product": {"code": "5449000000996", "product_name": "Mystery", "nutriments": {}}}
                """);

        assertFalse(client.findByBarcode(BARCODE).orElseThrow().hasNutritionData());
    }

    @Test
    void marksProductWithPartialNutrimentsAsHavingNoNutritionData() {
        respondWith("/api/v2/product/" + BARCODE, """
                {"status": 1, "product": {"code": "5449000000996", "product_name": "Partial",
                 "nutriments": {"energy-kcal_100g": 120, "fat_100g": 3}}}
                """);

        assertFalse(client.findByBarcode(BARCODE).orElseThrow().hasNutritionData());
    }

    @Test
    void nameSearchMapsEachProductAndSkipsUnnamedOnes() {
        respondWith("/cgi/search.pl", """
                {"products": [
                  {"code": "1", "product_name": "Known",
                   "nutriments": {"energy-kcal_100g": 50, "proteins_100g": 1, "fat_100g": 2,
                                  "carbohydrates_100g": 3}},
                  {"code": "2", "product_name": "Unknown", "nutriments": {}},
                  {"code": "3"}
                ]}
                """);

        List<Product> products = client.findByName("anything");

        assertEquals(List.of("Known", "Unknown"), products.stream().map(Product::getName).toList());
        assertTrue(products.get(0).hasNutritionData());
        assertFalse(products.get(1).hasNutritionData());
    }

    private void respondWith(String path, String json) {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        openFoodFacts.createContext(path, exchange -> {
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
    }
}
