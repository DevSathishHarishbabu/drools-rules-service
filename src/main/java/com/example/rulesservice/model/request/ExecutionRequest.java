package com.example.rulesservice.model.request;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ExecutionRequest {

    /**
     * List of facts. Each fact is a map with a "type" key indicating the
     * domain class ("Order", "Customer", "OrderItem") and the remaining keys
     * are the object fields. If "type" is absent the raw Map is used as-is.
     */
    private List<Map<String, Object>> facts;
}
