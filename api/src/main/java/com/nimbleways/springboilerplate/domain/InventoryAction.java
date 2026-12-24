package com.nimbleways.springboilerplate.domain;

import com.nimbleways.springboilerplate.entities.Product;
import java.time.LocalDate;

public enum InventoryAction {
    SELL, DELAY, OUT_OF_SEASON, CLEAR_SEASONAL_STOCK, EXPIRE, IGNORE;

    public static InventoryAction decide(Product product, LocalDate today) {
        return switch (product.getType()) {
            case "NORMAL" -> normal(product);
            case "SEASONAL" -> seasonal(product, today);
            case "EXPIRABLE" -> product.getAvailable() > 0 && product.getExpiryDate().isAfter(today)
                    ? SELL : EXPIRE;
            default -> IGNORE;
        };
    }

    private static InventoryAction normal(Product product) {
        if (product.getAvailable() > 0) {
            return SELL;
        }
        return product.getLeadTime() > 0 ? DELAY : IGNORE;
    }

    private static InventoryAction seasonal(Product product, LocalDate today) {
        LocalDate start = product.getSeasonStartDate();
        LocalDate end = product.getSeasonEndDate();
        if (today.isAfter(start) && today.isBefore(end) && product.getAvailable() > 0) {
            return SELL;
        }
        if (today.plusDays(product.getLeadTime()).isAfter(end)) {
            return CLEAR_SEASONAL_STOCK;
        }
        return today.isBefore(start) ? OUT_OF_SEASON : DELAY;
    }
}
