package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;

@Component
public class SeasonalProductHandler implements ProductHandler {

    private final ProductService productService;
    private final Clock clock;

    public SeasonalProductHandler(ProductService productService, Clock clock) {
        this.productService = productService;
        this.clock = clock;
    }

    @Override
    public boolean supports(Product product) {
        return product.getType().equals("SEASONAL");
    }

    @Override
    public void handle(Product product) {
        LocalDate today = LocalDate.now(clock);
        boolean inSeason = today.isAfter(product.getSeasonStartDate()) && today.isBefore(product.getSeasonEndDate());
        if (inSeason && product.getAvailable() > 0) {
            productService.sellOne(product);
        } else if (today.plusDays(product.getLeadTime()).isAfter(product.getSeasonEndDate())) {
            productService.markAsUnavailable(product);
        } else if (product.getSeasonStartDate().isAfter(today)) {
            productService.notifyUnavailable(product);
        } else {
            productService.notifyDelay(product.getLeadTime(), product);
        }
    }
}
