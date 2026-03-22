package com.example.rulesservice.controller;

import com.example.rulesservice.model.request.RuleCreateRequest;
import com.example.rulesservice.model.request.RuleUpdateRequest;
import com.example.rulesservice.model.response.RuleResponse;
import com.example.rulesservice.model.response.RuleSummaryResponse;
import com.example.rulesservice.service.RuleManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/rules")
@RequiredArgsConstructor
public class RuleManagementController {

    private final RuleManagementService ruleManagementService;

    /** Create a DRL rule from JSON body */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RuleResponse> createRule(@Valid @RequestBody RuleCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ruleManagementService.createRule(request));
    }

    /** Upload a decision table (.xlsx / .xls / .csv) */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RuleResponse> uploadDecisionTable(
            @RequestParam("name") String name,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ruleManagementService.createDecisionTable(name, description, file));
    }

    /** List all rules (summary, no content) */
    @GetMapping
    public ResponseEntity<List<RuleSummaryResponse>> getAllRules() {
        return ResponseEntity.ok(ruleManagementService.getAllRules());
    }

    /** Get a single rule with full content */
    @GetMapping("/{id}")
    public ResponseEntity<RuleResponse> getRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(ruleManagementService.getRuleById(id));
    }

    /** Update rule content / metadata */
    @PutMapping("/{id}")
    public ResponseEntity<RuleResponse> updateRule(
            @PathVariable Long id,
            @RequestBody RuleUpdateRequest request) {
        return ResponseEntity.ok(ruleManagementService.updateRule(id, request));
    }

    /** Delete a rule */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        ruleManagementService.deleteRule(id);
        return ResponseEntity.noContent().build();
    }

    /** Enable / disable a rule */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<RuleSummaryResponse> toggleRule(@PathVariable Long id) {
        return ResponseEntity.ok(ruleManagementService.toggleRule(id));
    }
}
