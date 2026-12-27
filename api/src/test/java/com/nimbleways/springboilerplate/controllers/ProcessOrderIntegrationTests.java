package com.nimbleways.springboilerplate.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.util.NestedServletException;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import com.nimbleways.springboilerplate.services.implementations.NotificationService;

/**
 * Describes how orders are processed today, through the real endpoint and database.
 * These tests are the safety net of the refactoring: they must keep passing unchanged.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProcessOrderIntegrationTests {

    private static final String NORMAL_NAME = "USB Cable";
    private static final String SEASONAL_NAME = "Watermelon";
    private static final String EXPIRABLE_NAME = "Milk";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @MockBean
    private NotificationService notificationService;

    // JUnit creates a new instance per test, so the date is read once per test.
    private final LocalDate today = LocalDate.now();

    // ---------- NORMAL ----------

    @Test
    void normalInStockIsSold() throws Exception {
        Product product = saveNormal(30, 15);

        processOrderOf(product);

        assertStock(29, product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void normalOutOfStockAnnouncesDelay() throws Exception {
        Product product = saveNormal(0, 15);

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyDelayNotification(15, NORMAL_NAME);
    }

    @Test
    void normalOutOfStockWithoutLeadTimeDoesNothing() throws Exception {
        Product product = saveNormal(0, 0);

        processOrderOf(product);

        assertStock(0, product);
        verifyNoInteractions(notificationService);
    }

    // ---------- SEASONAL ----------

    @Test
    void seasonalInSeasonAndInStockIsSold() throws Exception {
        Product product = saveSeasonal(30, 15, today.minusDays(2), today.plusDays(58));

        processOrderOf(product);

        assertStock(29, product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void seasonalOutOfStockAnnouncesDelayWhenRestockedBeforeLastDay() throws Exception {
        Product product = saveSeasonal(0, 10, today.minusDays(2), today.plusDays(11));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyDelayNotification(10, SEASONAL_NAME);
    }

    @Test
    void seasonalOutOfStockAnnouncesDelayWhenRestockedOnLastDay() throws Exception {
        Product product = saveSeasonal(0, 10, today.minusDays(2), today.plusDays(10));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyDelayNotification(10, SEASONAL_NAME);
    }

    @Test
    void seasonalOutOfStockIsUnavailableWhenRestockedAfterSeason() throws Exception {
        Product product = saveSeasonal(0, 10, today.minusDays(2), today.plusDays(9));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalBeforeSeasonIsUnavailableButKeepsStock() throws Exception {
        Product product = saveSeasonal(30, 10, today.plusDays(1), today.plusDays(11));

        processOrderOf(product);

        assertStock(30, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalBeforeSeasonKeepsStockWhenRestockedOnLastDay() throws Exception {
        Product product = saveSeasonal(30, 10, today.plusDays(1), today.plusDays(10));

        processOrderOf(product);

        assertStock(30, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalBeforeSeasonLosesStockWhenRestockedAfterSeason() throws Exception {
        Product product = saveSeasonal(30, 10, today.plusDays(1), today.plusDays(9));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalAfterSeasonIsUnavailableAndLosesStock() throws Exception {
        Product product = saveSeasonal(30, 10, today.minusDays(60), today.minusDays(1));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalOnFirstDayIsNotSoldAndAnnouncesDelay() throws Exception {
        Product product = saveSeasonal(30, 10, today, today.plusDays(10));

        processOrderOf(product);

        assertStock(30, product);
        verifyOnlyDelayNotification(10, SEASONAL_NAME);
    }

    @Test
    void seasonalOnFirstDayLosesStockWhenRestockedAfterSeason() throws Exception {
        Product product = saveSeasonal(30, 10, today, today.plusDays(9));

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalOnLastDayIsNotSoldAndLosesStock() throws Exception {
        Product product = saveSeasonal(30, 1, today.minusDays(60), today);

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyOutOfStockNotification(SEASONAL_NAME);
    }

    @Test
    void seasonalOnLastDayWithoutLeadTimeAnnouncesDelayOfZeroDays() throws Exception {
        Product product = saveSeasonal(30, 0, today.minusDays(60), today);

        processOrderOf(product);

        assertStock(30, product);
        verifyOnlyDelayNotification(0, SEASONAL_NAME);
    }

    // ---------- EXPIRABLE ----------

    @Test
    void expirableInStockAndNotExpiredIsSold() throws Exception {
        Product product = saveExpirable(30, today.plusDays(1));

        processOrderOf(product);

        assertStock(29, product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void expirableAlreadyExpiredIsUnavailableAndLosesStock() throws Exception {
        LocalDate yesterday = today.minusDays(1);
        Product product = saveExpirable(30, yesterday);

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyExpirationNotification(EXPIRABLE_NAME, yesterday);
    }

    @Test
    void expirableExpiringTodayIsUnavailableAndLosesStock() throws Exception {
        Product product = saveExpirable(30, today);

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyExpirationNotification(EXPIRABLE_NAME, today);
    }

    @Test
    void expirableOutOfStockSendsExpirationEvenIfNotExpired() throws Exception {
        LocalDate nextMonth = today.plusDays(30);
        Product product = saveExpirable(0, nextMonth);

        processOrderOf(product);

        assertStock(0, product);
        verifyOnlyExpirationNotification(EXPIRABLE_NAME, nextMonth);
    }

    // ---------- ORDER ----------

    @Test
    void eachProductOfAnOrderFollowsItsOwnRules() throws Exception {
        Product normal = saveNormal(0, 15);
        Product seasonal = saveSeasonal(30, 10, today.plusDays(1), today.plusDays(60));
        Product expirable = saveExpirable(20, today.plusDays(1));

        processOrderOf(normal, seasonal, expirable);

        assertStock(0, normal);
        assertStock(30, seasonal);
        assertStock(19, expirable);
        verify(notificationService).sendDelayNotification(15, NORMAL_NAME);
        verify(notificationService).sendOutOfStockNotification(SEASONAL_NAME);
        verifyNoMoreInteractions(notificationService);
    }

    @Test
    void unknownProductTypeIsIgnored() throws Exception {
        Product product = productRepository
                .save(new Product(null, 15, 30, "UNKNOWN", "Mystery box", null, null, null));

        processOrderOf(product);

        assertStock(30, product);
        verifyNoInteractions(notificationService);
    }

    @Test
    void unknownOrderFails() {
        long unknownOrderId = -1L;

        NestedServletException error = assertThrows(NestedServletException.class,
                () -> mockMvc.perform(post("/orders/{orderId}/processOrder", unknownOrderId)));

        assertEquals(NoSuchElementException.class, error.getCause().getClass());
        verifyNoInteractions(notificationService);
    }

    // ---------- Helpers ----------

    private Product saveNormal(int stock, int leadTime) {
        return productRepository.save(new Product(null, leadTime, stock, "NORMAL", NORMAL_NAME, null, null, null));
    }

    private Product saveSeasonal(int stock, int leadTime, LocalDate seasonStart, LocalDate seasonEnd) {
        return productRepository.save(
                new Product(null, leadTime, stock, "SEASONAL", SEASONAL_NAME, null, seasonStart, seasonEnd));
    }

    private Product saveExpirable(int stock, LocalDate expiryDate) {
        return productRepository.save(
                new Product(null, 15, stock, "EXPIRABLE", EXPIRABLE_NAME, expiryDate, null, null));
    }

    private void processOrderOf(Product... products) throws Exception {
        Order order = new Order();
        order.setItems(Set.of(products));
        Long orderId = orderRepository.save(order).getId();

        mockMvc.perform(post("/orders/{orderId}/processOrder", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(orderId));
    }

    private void assertStock(int expectedStock, Product product) {
        Product reloaded = productRepository.findById(product.getId()).orElseThrow();
        assertEquals(expectedStock, reloaded.getAvailable());
    }

    private void verifyOnlyDelayNotification(int leadTime, String productName) {
        verify(notificationService).sendDelayNotification(leadTime, productName);
        verifyNoMoreInteractions(notificationService);
    }

    private void verifyOnlyOutOfStockNotification(String productName) {
        verify(notificationService).sendOutOfStockNotification(productName);
        verifyNoMoreInteractions(notificationService);
    }

    private void verifyOnlyExpirationNotification(String productName, LocalDate expiryDate) {
        verify(notificationService).sendExpirationNotification(productName, expiryDate);
        verifyNoMoreInteractions(notificationService);
    }
}
