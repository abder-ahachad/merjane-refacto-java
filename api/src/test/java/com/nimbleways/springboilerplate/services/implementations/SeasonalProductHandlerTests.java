package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.utils.Annotations.UnitTest;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

@UnitTest
public class SeasonalProductHandlerTests {

    // For these tests, today is always 10 June 2024.
    private static final LocalDate TODAY = LocalDate.of(2024, 6, 10);
    private static final Clock CLOCK = Clock.fixed(
            TODAY.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);

    private final ProductService productService = Mockito.mock(ProductService.class);
    private final SeasonalProductHandler handler = new SeasonalProductHandler(productService, CLOCK);

    @Test
    public void sellsOneUnitWhenInSeasonAndInStock() {
        // GIVEN
        Product product = seasonalProduct(30, 15, TODAY.minusDays(2), TODAY.plusDays(58));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).sellOne(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void announcesDelayWhenRestockedBeforeLastDay() {
        // GIVEN
        Product product = seasonalProduct(0, 10, TODAY.minusDays(2), TODAY.plusDays(11));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyDelay(10, product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isUnavailableWhenRestockedAfterSeason() {
        // GIVEN
        Product product = seasonalProduct(0, 10, TODAY.minusDays(2), TODAY.plusDays(9));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void keepsStockWhenSeasonHasNotStarted() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY.plusDays(1), TODAY.plusDays(11));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isUnavailableWhenSeasonIsFinished() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY.minusDays(60), TODAY.minusDays(1));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void announcesDelayOnFirstDayOfSeason() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY, TODAY.plusDays(10));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyDelay(10, product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isUnavailableOnLastDayOfSeason() {
        // GIVEN
        Product product = seasonalProduct(30, 1, TODAY.minusDays(60), TODAY);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void announcesDelayWhenRestockedOnLastDay() {
        // GIVEN
        Product product = seasonalProduct(0, 10, TODAY.minusDays(2), TODAY.plusDays(10));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyDelay(10, product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void keepsStockBeforeSeasonWhenRestockedOnLastDay() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY.plusDays(1), TODAY.plusDays(10));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isUnavailableBeforeSeasonWhenRestockedAfterSeason() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY.plusDays(1), TODAY.plusDays(9));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void isUnavailableOnFirstDayWhenRestockedAfterSeason() {
        // GIVEN
        Product product = seasonalProduct(30, 10, TODAY, TODAY.plusDays(9));

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).markAsUnavailable(product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    @Test
    public void announcesDelayOfZeroDaysOnLastDayWithoutLeadTime() {
        // GIVEN
        Product product = seasonalProduct(30, 0, TODAY.minusDays(60), TODAY);

        // WHEN
        handler.handle(product);

        // THEN
        Mockito.verify(productService).notifyDelay(0, product);
        Mockito.verifyNoMoreInteractions(productService);
    }

    private Product seasonalProduct(int stock, int leadTime, LocalDate seasonStart, LocalDate seasonEnd) {
        return new Product(null, leadTime, stock, "SEASONAL", "Watermelon", null, seasonStart, seasonEnd);
    }
}
