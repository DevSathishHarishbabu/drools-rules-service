package com.example.rulesservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    private String productId;
    private int quantity;
    private double unitPrice;

    public double getSubtotal() {
        return quantity * unitPrice;
    }
}
