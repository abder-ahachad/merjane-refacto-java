package com.nimbleways.springboilerplate.services.implementations;

import org.springframework.stereotype.Component;

import com.nimbleways.springboilerplate.entities.Product;

@Component
public class NormalProductHandler implements ProductHandler {

    private final ProductService productService;

    public NormalProductHandler(ProductService productService) {
        this.productService = productService;
    }

    @Override
    public boolean supports(Product product) {
        return product.getType().equals("NORMAL");
    }

    @Override
    public void handle(Product product) {
        if (product.getAvailable() > 0) {
            productService.sellOne(product);
        } else if (product.getLeadTime() > 0) {
            productService.notifyDelay(product.getLeadTime(), product);
        }
    }
}
