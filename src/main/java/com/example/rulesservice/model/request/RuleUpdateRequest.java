package com.example.rulesservice.model.request;

import lombok.Data;

@Data
public class RuleUpdateRequest {

    private String name;
    private String description;
    private String content;
}
