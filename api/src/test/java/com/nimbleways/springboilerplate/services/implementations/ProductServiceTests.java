package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@UnitTest
public class ProductServiceTests {

    @Mock
    private NotificationService notificationService;
    @Mock
    private ProductRepository productRepository;
    @InjectMocks
    private ProductService productService;

    @Test
    public void sellOneRemovesOneUnitAndSavesTheProduct() {
        // GIVEN
        Product product = new Product(null, 15, 30, "NORMAL", "USB Cable", null, null, null);

        // WHEN
        productService.sellOne(product);

        // THEN
        assertEquals(29, product.getAvailable());
        Mockito.verify(productRepository).save(product);
        Mockito.verifyNoInteractions(notificationService);
    }

    @Test
    public void notifyUnavailableNotifiesTheCustomerAndKeepsTheStock() {
        // GIVEN
        Product product = new Product(null, 15, 30, "SEASONAL", "Watermelon", null, null, null);

        // WHEN
        productService.notifyUnavailable(product);

        // THEN
        Mockito.verify(notificationService).sendOutOfStockNotification("Watermelon");
        assertEquals(30, product.getAvailable());
    }

    @Test
    public void markAsUnavailableNotifiesTheCustomerAndSetsTheStockToZero() {
        // GIVEN
        Product product = new Product(null, 15, 30, "SEASONAL", "Grapes", null, null, null);

        // WHEN
        productService.markAsUnavailable(product);

        // THEN
        Mockito.verify(notificationService).sendOutOfStockNotification("Grapes");
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
    }

    @Test
    public void markAsExpiredNotifiesTheCustomerAndSetsTheStockToZero() {
        // GIVEN
        LocalDate expiryDate = LocalDate.of(2024, 6, 10);
        Product product = new Product(null, 15, 30, "EXPIRABLE", "Milk", expiryDate, null, null);

        // WHEN
        productService.markAsExpired(product);

        // THEN
        Mockito.verify(notificationService).sendExpirationNotification("Milk", expiryDate);
        assertEquals(0, product.getAvailable());
        Mockito.verify(productRepository).save(product);
    }
}
