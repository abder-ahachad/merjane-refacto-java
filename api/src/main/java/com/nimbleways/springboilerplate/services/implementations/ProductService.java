package com.nimbleways.springboilerplate.services.implementations;

import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository pr;
    private final NotificationService ns;

    public ProductService(ProductRepository pr, NotificationService ns) {
        this.pr = pr;
        this.ns = ns;
    }

    public void sellOne(Product product) {
        product.setAvailable(product.getAvailable() - 1);
        pr.save(product);
    }

    public void notifyDelay(int leadTime, Product p) {
        p.setLeadTime(leadTime);
        pr.save(p);
        ns.sendDelayNotification(leadTime, p.getName());
    }

    public void notifyUnavailable(Product product) {
        ns.sendOutOfStockNotification(product.getName());
    }

    public void markAsUnavailable(Product product) {
        notifyUnavailable(product);
        product.setAvailable(0);
        pr.save(product);
    }

    public void markAsExpired(Product product) {
        ns.sendExpirationNotification(product.getName(), product.getExpiryDate());
        product.setAvailable(0);
        pr.save(product);
    }
}
