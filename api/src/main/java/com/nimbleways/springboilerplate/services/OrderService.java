package com.nimbleways.springboilerplate.services;

import com.nimbleways.springboilerplate.entities.Order;
import com.nimbleways.springboilerplate.repositories.OrderRepository;
import com.nimbleways.springboilerplate.services.implementations.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderRepository orders;
    private final ProductService products;

    public Long process(Long orderId) {
        Order order = orders.findById(orderId).orElseThrow();
        LocalDate today = LocalDate.now();
        order.getItems().forEach(product -> products.process(product, today));
        return order.getId();
    }
}
