package com.nimbleways.springboilerplate.services.implementations;

import java.util.List;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository or;
    private final List<ProductHandler> productHandlers;

    public OrderService(OrderRepository or, List<ProductHandler> productHandlers) {
        this.or = or;
        this.productHandlers = productHandlers;
    }

    public void processOrder(Long orderId) {
        Order order = or.findById(orderId).get();
        for (Product product : order.getItems()) {
            processProduct(product);
        }
    }

    // A product whose type has no handler is ignored.
    private void processProduct(Product product) {
        for (ProductHandler handler : productHandlers) {
            if (handler.supports(product)) {
                handler.handle(product);
                return;
            }
        }
    }
}
