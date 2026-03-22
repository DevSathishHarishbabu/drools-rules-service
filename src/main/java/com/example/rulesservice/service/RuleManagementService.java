package com.example.rulesservice.service;

import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.exception.RuleNotFoundException;
import com.example.rulesservice.model.request.RuleCreateRequest;
import com.example.rulesservice.model.request.RuleUpdateRequest;
import com.example.rulesservice.model.response.RuleResponse;
import com.example.rulesservice.model.response.RuleSummaryResponse;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleManagementService {

    private final RuleDefinitionRepository repository;
    private final KieContainerManager kieContainerManager;
    private final DecisionTableConverter decisionTableConverter;

    @Transactional
    public RuleResponse createRule(RuleCreateRequest request) {
        if (repository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Rule with name '" + request.getName() + "' already exists");
        }

        RuleDefinition rule = RuleDefinition.builder()
                .name(request.getName())
                .description(request.getDescription())
                .ruleType(request.getRuleType())
                .content(request.getContent())
                .active(true)
                .build();

        rule = repository.save(rule);
        log.info("Created rule '{}' (id={})", rule.getName(), rule.getId());
        kieContainerManager.rebuild();
        return RuleResponse.from(rule);
    }

    @Transactional
    public RuleResponse createDecisionTable(String name, String description, MultipartFile file) throws IOException {
        if (repository.existsByName(name)) {
            throw new IllegalArgumentException("Rule with name '" + name + "' already exists");
        }

        byte[] bytes = file.getBytes();
        String base64Content = decisionTableConverter.encodeToBase64(bytes);

        // Validate by attempting conversion
        decisionTableConverter.convertBytesToDrl(bytes, file.getOriginalFilename());

        RuleDefinition rule = RuleDefinition.builder()
                .name(name)
                .description(description)
                .ruleType(RuleType.DECISION_TABLE)
                .content(base64Content)
                .originalFileName(file.getOriginalFilename())
                .active(true)
                .build();

        rule = repository.save(rule);
        log.info("Created decision table rule '{}' (id={})", rule.getName(), rule.getId());
        kieContainerManager.rebuild();
        return RuleResponse.from(rule);
    }

    public List<RuleSummaryResponse> getAllRules() {
        return repository.findAll().stream()
                .map(RuleSummaryResponse::from)
                .collect(Collectors.toList());
    }

    public RuleResponse getRuleById(Long id) {
        return RuleResponse.from(findById(id));
    }

    @Transactional
    public RuleResponse updateRule(Long id, RuleUpdateRequest request) {
        RuleDefinition rule = findById(id);

        if (request.getName() != null && !request.getName().equals(rule.getName())) {
            if (repository.existsByName(request.getName())) {
                throw new IllegalArgumentException("Rule with name '" + request.getName() + "' already exists");
            }
            rule.setName(request.getName());
        }
        if (request.getDescription() != null) {
            rule.setDescription(request.getDescription());
        }
        if (request.getContent() != null) {
            rule.setContent(request.getContent());
        }

        rule = repository.save(rule);
        log.info("Updated rule '{}' (id={})", rule.getName(), rule.getId());
        kieContainerManager.rebuild();
        return RuleResponse.from(rule);
    }

    @Transactional
    public void deleteRule(Long id) {
        RuleDefinition rule = findById(id);
        repository.delete(rule);
        log.info("Deleted rule '{}' (id={})", rule.getName(), id);
        kieContainerManager.rebuild();
    }

    @Transactional
    public RuleSummaryResponse toggleRule(Long id) {
        RuleDefinition rule = findById(id);
        rule.setActive(!rule.isActive());
        rule = repository.save(rule);
        log.info("Toggled rule '{}' (id={}) -> active={}", rule.getName(), id, rule.isActive());
        kieContainerManager.rebuild();
        return RuleSummaryResponse.from(rule);
    }

    private RuleDefinition findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuleNotFoundException(id));
    }
}
