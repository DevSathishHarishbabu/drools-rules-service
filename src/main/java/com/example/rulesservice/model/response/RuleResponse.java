package com.example.rulesservice.model.response;

import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RuleResponse {

    private Long id;
    private String name;
    private String description;
    private RuleType ruleType;
    private String content;
    private String originalFileName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RuleResponse from(RuleDefinition entity) {
        return RuleResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .ruleType(entity.getRuleType())
                .content(entity.getContent())
                .originalFileName(entity.getOriginalFileName())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
