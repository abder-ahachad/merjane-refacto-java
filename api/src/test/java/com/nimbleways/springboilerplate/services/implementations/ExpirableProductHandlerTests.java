package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

@UnitTest
public class ExpirableProductHandlerTests {

    // For these tests, today is always 10 June 2024.
    private static final LocalDate TODAY = LocalDate.of(2024, 6, 10);
    private static final Clock CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private final ProductService productService = Mockito.mock(ProductService.class);
    private final ExpirableProductHandler handler = new ExpirableProductHandler(productService, CLOCK);

    @Test
    public void sellsOneUnitWhenInStockAndNotExpired() {
        // GIVEN
        Product product = expirableProduct(30, TODAY.plusDays(1));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).sellOne(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isExpiredWhenExpiryDateHasPassed() {
        // GIVEN
        Product product = expirableProduct(30, TODAY.minusDays(1));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsExpired(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isExpiredWhenExpiryDateIsToday() {
        // GIVEN
        Product product = expirableProduct(30, TODAY);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsExpired(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isExpiredWhenOutOfStockEvenIfNotExpired() {
        // GIVEN
        Product product = expirableProduct(0, TODAY.plusDays(30));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsExpired(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    private Product expirableProduct(int stock, LocalDate expiryDate) {
        return new Product(null, 15, stock, "EXPIRABLE", "Milk", expiryDate, null, null);
    }
}
