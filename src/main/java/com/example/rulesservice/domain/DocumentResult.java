package com.example.rulesservice.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DocumentResult {

    private final List<String> requiredDocuments = new ArrayList<>();

    public void addDocument(String document) {
        if (!requiredDocuments.contains(document)) {
            requiredDocuments.add(document);
        }
    }
}
