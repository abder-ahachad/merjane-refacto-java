package com.nimbleways.springboilerplate.services.implementations;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;

@Component
public class ExpirableProductHandler implements ProductHandler {

    private final ProductService productService;
    private final Clock clock;

    public ExpirableProductHandler(ProductService productService, Clock clock) {
        this.productService = productService;
        this.clock = clock;
    }

    @Override
    public boolean supports(Product product) {
        return product.getType().equals("EXPIRABLE");
    }

    @Override
    public void handle(Product product) {
        LocalDate today = LocalDate.now(clock);
        if (product.getAvailable() > 0 && product.getExpiryDate().isAfter(today)) {
            productService.sellOne(product);
        } else {
            productService.markAsExpired(product);
        }
    }
}
