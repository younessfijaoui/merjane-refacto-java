package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ProductServiceTests {
    private static final LocalDate TODAY = LocalDate.of(2025, 6, 10);
    private final ProductRepository products = mock(ProductRepository.class);
    private final NotificationService notices = mock(NotificationService.class);
    private final ProductService service = new ProductService(products, notices);

    @ParameterizedTest
    @CsvSource({
            "NORMAL,  1, 0, 0",
            "NORMAL,  4, 3, 3",
            "NORMAL,  0, 3, 0",
            "NORMAL,  0, 0, 0",
            "NORMAL,  0,-1, 0",
            "UNKNOWN, 4, 3, 4"
    })
    void normalAndUnknownTypes(String type, int stock, int leadTime, int expected) {
        Product product = new Product(null, leadTime, stock, type, "Cable", null, null, null);
        service.process(product, TODAY);

        assertEquals(expected, product.getAvailable());
        if (expected < stock) {
            verify(products).save(product);
        } else if (stock == 0 && leadTime > 0) {
            verify(products).save(product);
            verify(notices).sendDelayNotification(leadTime, "Cable");
        }
        verifyNoMoreInteractions(products, notices);
    }

    @ParameterizedTest
    @CsvSource({
            "2,  1, 1",
            "2,  0, 0",
            "2, -1, 0",
            "0,  1, 0"
    })
    void expirableStock(int stock, int daysUntilExpiry, int expected) {
        LocalDate expiry = TODAY.plusDays(daysUntilExpiry);
        Product product = new Product(null, 3, stock, "EXPIRABLE", "Milk", expiry, null, null);
        service.process(product, TODAY);

        assertEquals(expected, product.getAvailable());
        verify(products).save(product);
        if (expected == 0) {
            verify(notices).sendExpirationNotification("Milk", expiry);
        }
        verifyNoMoreInteractions(products, notices);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "in season with slow delivery, 2, -1, 5, 6, 1, NONE",
            "before season,                2,  1, 5, 2, 2, UNAVAILABLE",
            "before season late delivery,  2,  1, 5, 6, 0, UNAVAILABLE",
            "first day,                    2,  0, 5, 1, 2, DELAY",
            "delivery within season,       0, -1, 5, 2, 0, DELAY",
            "delivery on last day,         0, -1, 5, 5, 0, DELAY",
            "delivery too late,            0, -1, 5, 6, 0, UNAVAILABLE",
            "last day immediate delivery,  2, -2, 0, 0, 2, DELAY",
            "last day late delivery,       2, -2, 0, 1, 0, UNAVAILABLE",
            "after season,                 2, -5,-1, 1, 0, UNAVAILABLE"
    })
    void seasonalStock(String scenario, int stock, int start, int end, int leadTime, int expected, String notice) {
        Product product = new Product(null, leadTime, stock, "SEASONAL", "Grapes", null,
                TODAY.plusDays(start), TODAY.plusDays(end));
        service.process(product, TODAY);

        assertEquals(expected, product.getAvailable(), scenario);
        verify(products).save(product);
        switch (notice) {
            case "DELAY" -> verify(notices).sendDelayNotification(leadTime, "Grapes");
            case "UNAVAILABLE" -> verify(notices).sendOutOfStockNotification("Grapes");
            case "NONE" -> verifyNoInteractions(notices);
            default -> throw new AssertionError(notice);
        }
        verifyNoMoreInteractions(products, notices);
    }
}
