package pl.pwr.foodapp.product.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.pwr.foodapp.nutrition.MacroNutrients;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductCatalogServiceTest {

    private static final String BARCODE = "5449000000996";

    @Mock
    private ProductRepository products;

    @Mock
    private FoodDataProvider foodData;

    @InjectMocks
    private ProductCatalogService catalog;

    private final Product cola = new Product(BARCODE, "Cola", "Brand", null, MacroNutrients.of(42, 0, 0, 10.6));

    @Test
    void numericQuerySearchesByBarcode() {
        when(foodData.findByBarcode(BARCODE)).thenReturn(Optional.of(cola));

        assertEquals(List.of(cola), catalog.search(BARCODE));
        verify(foodData, never()).findByName(anyString());
    }

    @Test
    void unknownBarcodeGivesEmptyResult() {
        when(foodData.findByBarcode(BARCODE)).thenReturn(Optional.empty());

        assertTrue(catalog.search(BARCODE).isEmpty());
    }

    @Test
    void textQuerySearchesByName() {
        when(foodData.findByName("cola")).thenReturn(List.of(cola));

        assertEquals(List.of(cola), catalog.search("cola"));
        verify(foodData, never()).findByBarcode(anyString());
    }

    @Test
    void queryIsTrimmedBeforeSearching() {
        when(foodData.findByBarcode(BARCODE)).thenReturn(Optional.of(cola));

        assertEquals(List.of(cola), catalog.search("  " + BARCODE + " "));
    }

    @Test
    void blankQueryGivesEmptyResultWithoutCallingProvider() {
        assertTrue(catalog.search("   ").isEmpty());
        verifyNoInteractions(foodData);
    }

    @Test
    void savesProductWithNewBarcode() {
        when(products.existsByBarcode(BARCODE)).thenReturn(false);
        when(products.save(cola)).thenReturn(cola);

        assertSame(cola, catalog.save(cola));
    }

    @Test
    void rejectsDuplicateBarcode() {
        when(products.existsByBarcode(BARCODE)).thenReturn(true);

        assertThrows(DuplicateBarcodeException.class, () -> catalog.save(cola));
        verify(products, never()).save(any());
    }

    @Test
    void findAllReturnsSavedProducts() {
        when(products.findAll()).thenReturn(List.of(cola));

        assertEquals(List.of(cola), catalog.findAll());
    }

    @Test
    void deletesExistingProduct() {
        when(products.existsById("id-1")).thenReturn(true);

        catalog.delete("id-1");

        verify(products).deleteById("id-1");
    }

    @Test
    void deletingUnknownProductFails() {
        when(products.existsById("missing")).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> catalog.delete("missing"));
        verify(products, never()).deleteById(anyString());
    }
}
