package com.example.rulesservice.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Customer {

    public enum CustomerTier {
        STANDARD, GOLD, PLATINUM
    }

    private String customerId;
    private String name;
    private CustomerTier tier;
}
