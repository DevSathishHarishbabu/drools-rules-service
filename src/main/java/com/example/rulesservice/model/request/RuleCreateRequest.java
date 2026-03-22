package com.example.rulesservice.model.request;

import com.example.rulesservice.enums.RuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RuleCreateRequest {

    @NotBlank(message = "Rule name is required")
    private String name;

    private String description;

    @NotNull(message = "Rule type is required")
    private RuleType ruleType;

    @NotBlank(message = "Rule content is required")
    private String content;
}
