package com.example.rulesservice.controller;

import com.example.rulesservice.domain.DocumentRequest;
import com.example.rulesservice.domain.DocumentResult;
import com.example.rulesservice.domain.Order;
import com.example.rulesservice.service.DemoDocumentService;
import com.example.rulesservice.service.DemoOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
public class DemoController {

    private final DemoOrderService demoOrderService;
    private final DemoDocumentService demoDocumentService;

    /**
     * Apply discount rules to an Order and return the enriched Order.
     */
    @PostMapping("/order/discount")
    public ResponseEntity<Order> applyOrderDiscount(@RequestBody Order order) {
        return ResponseEntity.ok(demoOrderService.applyDiscounts(order));
    }

    /**
     * Return the list of required documents for the given Country, State, Year and Age.
     */
    @PostMapping("/documents/required")
    public ResponseEntity<DocumentResult> getRequiredDocuments(@RequestBody DocumentRequest request) {
        return ResponseEntity.ok(demoDocumentService.getRequiredDocuments(request));
    }
}
