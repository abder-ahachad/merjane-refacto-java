package com.nimbleways.springboilerplate.services.implementations;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;

@Service
public class ProductService {

    @Autowired
    ProductRepository pr;

    @Autowired
    NotificationService ns;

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

    public void handleSeasonalProduct(Product p) {
        if (LocalDate.now().plusDays(p.getLeadTime()).isAfter(p.getSeasonEndDate())) {
            markAsUnavailable(p);
        } else if (p.getSeasonStartDate().isAfter(LocalDate.now())) {
            notifyUnavailable(p);
        } else {
            notifyDelay(p.getLeadTime(), p);
        }
    }

    public void handleExpiredProduct(Product p) {
        if (p.getAvailable() > 0 && p.getExpiryDate().isAfter(LocalDate.now())) {
            sellOne(p);
        } else {
            markAsExpired(p);
        }
    }
}