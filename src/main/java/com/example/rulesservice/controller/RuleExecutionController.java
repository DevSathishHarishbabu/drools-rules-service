package com.example.rulesservice.controller;

import com.example.rulesservice.model.request.ExecutionRequest;
import com.example.rulesservice.model.response.ExecutionResponse;
import com.example.rulesservice.service.RuleExecutionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/execute")
@RequiredArgsConstructor
public class RuleExecutionController {

    private final RuleExecutionService ruleExecutionService;

    /** Execute all active rules against the provided facts */
    @PostMapping
    public ResponseEntity<ExecutionResponse> executeAll(@RequestBody ExecutionRequest request) {
        return ResponseEntity.ok(ruleExecutionService.executeAllRules(request));
    }

    /** Execute a single rule (by id) against the provided facts */
    @PostMapping("/{ruleId}")
    public ResponseEntity<ExecutionResponse> executeSingle(
            @PathVariable Long ruleId,
            @RequestBody ExecutionRequest request) {
        return ResponseEntity.ok(ruleExecutionService.executeSingleRule(ruleId, request));
    }
}
