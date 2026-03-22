package com.example.rulesservice.controller;

import com.example.rulesservice.domain.Customer;
import com.example.rulesservice.domain.Order;
import com.example.rulesservice.domain.OrderItem;
import com.example.rulesservice.service.DemoOrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DemoController.class)
class DemoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DemoOrderService demoOrderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void applyOrderDiscount_returnsEnrichedOrder() throws Exception {
        Order input = Order.builder()
                .orderId("ORD-1")
                .customer(Customer.builder()
                        .customerId("C1")
                        .name("Bob")
                        .tier(Customer.CustomerTier.GOLD)
                        .build())
                .items(List.of(
                        OrderItem.builder().productId("P1").quantity(1).unitPrice(100.0).build(),
                        OrderItem.builder().productId("P2").quantity(1).unitPrice(60.0).build(),
                        OrderItem.builder().productId("P3").quantity(1).unitPrice(50.0).build(),
                        OrderItem.builder().productId("P4").quantity(1).unitPrice(40.0).build()
                ))
                .build();

        Order result = Order.builder()
                .orderId("ORD-1")
                .customer(input.getCustomer())
                .items(input.getItems())
                .orderTotal(250.0)
                .discountPercent(20.0)
                .freeShipping(true)
                .appliedDiscounts(Map.of("Volume15", 15.0, "GoldTier", 5.0))
                .build();

        when(demoOrderService.applyDiscounts(any())).thenReturn(result);

        mockMvc.perform(post("/api/demo/order/discount")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value("ORD-1"))
                .andExpect(jsonPath("$.discountPercent").value(20.0))
                .andExpect(jsonPath("$.freeShipping").value(true));
    }
}
