package com.example.rulesservice.controller;

import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.model.request.RuleCreateRequest;
import com.example.rulesservice.model.response.RuleResponse;
import com.example.rulesservice.model.response.RuleSummaryResponse;
import com.example.rulesservice.service.RuleManagementService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RuleManagementController.class)
class RuleManagementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RuleManagementService ruleManagementService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createRule_returnsCreated() throws Exception {
        RuleCreateRequest req = new RuleCreateRequest();
        req.setName("Test Rule");
        req.setRuleType(RuleType.DRL);
        req.setContent("package com.example.rules; rule \"R\" when then end");

        RuleResponse response = RuleResponse.builder()
                .id(1L)
                .name("Test Rule")
                .ruleType(RuleType.DRL)
                .content(req.getContent())
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(ruleManagementService.createRule(any())).thenReturn(response);

        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Rule"));
    }

    @Test
    void getAllRules_returnsList() throws Exception {
        RuleSummaryResponse summary = RuleSummaryResponse.builder()
                .id(1L)
                .name("Order Discount Rules")
                .ruleType(RuleType.DRL)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(ruleManagementService.getAllRules()).thenReturn(List.of(summary));

        mockMvc.perform(get("/api/rules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Order Discount Rules"))
                .andExpect(jsonPath("$[0].ruleType").value("DRL"));
    }

    @Test
    void createRule_withMissingName_returns400() throws Exception {
        RuleCreateRequest req = new RuleCreateRequest();
        req.setRuleType(RuleType.DRL);
        req.setContent("package com.example.rules; rule \"R\" when then end");

        mockMvc.perform(post("/api/rules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void toggleRule_returnsUpdatedSummary() throws Exception {
        RuleSummaryResponse toggled = RuleSummaryResponse.builder()
                .id(1L)
                .name("Order Discount Rules")
                .ruleType(RuleType.DRL)
                .active(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(ruleManagementService.toggleRule(1L)).thenReturn(toggled);

        mockMvc.perform(patch("/api/rules/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deleteRule_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/api/rules/1"))
                .andExpect(status().isNoContent());
    }
}
