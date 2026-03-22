package com.example.rulesservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {

    private String orderId;
    private Customer customer;

    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    private double orderTotal;
    private double discountPercent;
    private boolean freeShipping;

    @Builder.Default
    private Map<String, Double> appliedDiscounts = new HashMap<>();

    public void calculateTotal() {
        this.orderTotal = items.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
    }

    public void addDiscount(String reason, double percent) {
        appliedDiscounts.put(reason, percent);
        this.discountPercent += percent;
    }

    public double getFinalTotal() {
        return orderTotal * (1.0 - discountPercent / 100.0);
    }
}
