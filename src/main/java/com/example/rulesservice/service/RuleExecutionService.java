package com.example.rulesservice.service;

import com.example.rulesservice.domain.Customer;
import com.example.rulesservice.domain.Order;
import com.example.rulesservice.domain.OrderItem;
import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.exception.RuleNotFoundException;
import com.example.rulesservice.model.request.ExecutionRequest;
import com.example.rulesservice.model.response.ExecutionResponse;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.event.rule.DefaultAgendaEventListener;
import org.kie.api.event.rule.MatchCreatedEvent;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.StatelessKieSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class RuleExecutionService {

    private final KieContainerManager kieContainerManager;
    private final RuleDefinitionRepository ruleDefinitionRepository;
    private final ObjectMapper objectMapper;

    /**
     * Executes all active rules against the provided facts.
     */
    public ExecutionResponse executeAllRules(ExecutionRequest request) {
        KieContainer container = kieContainerManager.getKieContainer();
        if (container == null) {
            return ExecutionResponse.builder()
                    .success(false)
                    .message("No active rules available")
                    .firedRules(List.of())
                    .rulesCount(0)
                    .build();
        }
        return execute(container, request.getFacts());
    }

    /**
     * Executes a single rule (by ID) against the provided facts using a
     * throwaway KieContainer.
     */
    public ExecutionResponse executeSingleRule(Long ruleId, ExecutionRequest request) {
        RuleDefinition rule = ruleDefinitionRepository.findById(ruleId)
                .orElseThrow(() -> new RuleNotFoundException(ruleId));

        KieContainer singleContainer = kieContainerManager.buildSingleRuleContainer(rule);
        try {
            return execute(singleContainer, request.getFacts());
        } finally {
            singleContainer.dispose();
        }
    }

    private ExecutionResponse execute(KieContainer container, List<Map<String, Object>> factMaps) {
        StatelessKieSession session = container.newStatelessKieSession();
        List<String> firedRules = new ArrayList<>();

        session.addEventListener(new DefaultAgendaEventListener() {
            @Override
            public void matchCreated(MatchCreatedEvent event) {
                // not needed
            }

            @Override
            public void afterMatchFired(org.kie.api.event.rule.AfterMatchFiredEvent event) {
                firedRules.add(event.getMatch().getRule().getName());
            }
        });

        List<Object> facts = deserializeFacts(factMaps);
        session.execute(facts);

        log.info("Executed rules. Fired: {}", firedRules);

        return ExecutionResponse.builder()
                .success(true)
                .firedRules(firedRules)
                .rulesCount(firedRules.size())
                .message("Execution completed. " + firedRules.size() + " rule(s) fired.")
                .build();
    }

    /**
     * Deserializes a list of fact maps into domain objects or raw Maps.
     */
    @SuppressWarnings("unchecked")
    private List<Object> deserializeFacts(List<Map<String, Object>> factMaps) {
        if (factMaps == null) return List.of();

        List<Object> facts = new ArrayList<>();
        for (Map<String, Object> factMap : factMaps) {
            String type = (String) factMap.get("type");
            Map<String, Object> data = factMap.containsKey("type")
                    ? factMap.entrySet().stream()
                        .filter(e -> !e.getKey().equals("type"))
                        .collect(java.util.stream.Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
                    : factMap;

            if ("Order".equals(type)) {
                facts.add(objectMapper.convertValue(data, Order.class));
            } else if ("Customer".equals(type)) {
                facts.add(objectMapper.convertValue(data, Customer.class));
            } else if ("OrderItem".equals(type)) {
                facts.add(objectMapper.convertValue(data, OrderItem.class));
            } else {
                facts.add(factMap);
            }
        }
        return facts;
    }
}
