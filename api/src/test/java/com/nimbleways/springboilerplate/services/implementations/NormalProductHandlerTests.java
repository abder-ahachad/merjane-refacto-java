package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

@UnitTest
public class NormalProductHandlerTests {

    private final ProductService productService = Mockito.mock(ProductService.class);
    private final NormalProductHandler handler = new NormalProductHandler(productService);

    @Test
    public void sellsOneUnitWhenInStock() {
        // GIVEN
        Product product = normalProduct(30, 15);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).sellOne(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void announcesDelayWhenOutOfStock() {
        // GIVEN
        Product product = normalProduct(0, 15);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyDelay(15, product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void doesNothingWhenOutOfStockWithoutLeadTime() {
        // GIVEN
        Product product = normalProduct(0, 0);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verifyNoInteractions(productService);
    }

    private Product normalProduct(int stock, int leadTime) {
        return new Product(null, leadTime, stock, "NORMAL", "USB Cable", null, null, null);
    }
}
