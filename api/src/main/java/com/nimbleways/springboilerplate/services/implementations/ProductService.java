package com.nimbleways.springboilerplate.services.implementations;

import com.nimbleways.springboilerplate.domain.InventoryAction;
import com.nimbleways.springboilerplate.entities.Product;
import com.nimbleways.springboilerplate.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository products;
    private final NotificationService notifications;

    public void process(Product product, LocalDate today) {
        switch (InventoryAction.decide(product, today)) {
            case SELL -> product.setAvailable(product.getAvailable() - 1);
            case DELAY -> {
                products.save(product);
                notifications.sendDelayNotification(product.getLeadTime(), product.getName());
                return;
            }
            case OUT_OF_SEASON -> notifications.sendOutOfStockNotification(product.getName());
            case CLEAR_SEASONAL_STOCK -> {
                notifications.sendOutOfStockNotification(product.getName());
                product.setAvailable(0);
            }
            case EXPIRE -> {
                notifications.sendExpirationNotification(product.getName(), product.getExpiryDate());
                product.setAvailable(0);
            }
            case IGNORE -> {
                return;
            }
        }
        products.save(product);
    }
}
