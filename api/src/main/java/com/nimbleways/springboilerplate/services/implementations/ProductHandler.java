package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.entities.Product;

/**
 * Holds the rules of one product type.
 * To support a new type, add a class that implements this interface.
 */
public interface ProductHandler {

    boolean supports(Product product);

    void handle(Product product);
}
