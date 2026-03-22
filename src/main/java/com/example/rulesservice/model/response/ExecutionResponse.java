package com.example.rulesservice.model.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class ExecutionResponse {

    private boolean success;
    private List<String> firedRules;
    private int rulesCount;
    private Map<String, Object> resultFacts;
    private String message;
}
