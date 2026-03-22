package com.example.rulesservice.service;

import com.example.rulesservice.domain.Customer;
import com.example.rulesservice.domain.Order;
import com.example.rulesservice.domain.OrderItem;
import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.model.request.ExecutionRequest;
import com.example.rulesservice.model.response.ExecutionResponse;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RuleExecutionServiceTest {

    @Mock
    private KieContainerManager kieContainerManager;

    @Mock
    private RuleDefinitionRepository repository;

    private RuleExecutionService executionService;
    private KieContainerManager realManager;

    private static final String DISCOUNT_DRL =
        "package com.example.rulesservice.rules;\n" +
        "import com.example.rulesservice.domain.Order;\n" +
        "rule \"15% Discount\"\n" +
        "  when $o: Order(orderTotal > 200)\n" +
        "  then $o.addDiscount(\"Vol15\", 15.0);\n" +
        "end\n";

    @BeforeEach
    void setUp() {
        DecisionTableConverter converter = new DecisionTableConverter();
        realManager = new KieContainerManager(repository, converter);
        executionService = new RuleExecutionService(realManager, repository, new ObjectMapper());
    }

    @Test
    void executeSingleRule_appliesDiscountRule() {
        RuleDefinition rule = buildRule(1L, "15% Discount", DISCOUNT_DRL);
        when(repository.findById(1L)).thenReturn(Optional.of(rule));

        // Build a throwaway container to power the real manager's single-rule execution
        Order order = Order.builder()
                .orderId("ORD-TEST")
                .orderTotal(250.0)
                .build();

        ExecutionRequest request = new ExecutionRequest();
        request.setFacts(List.of(Map.of("type", "Order",
                "orderId", "ORD-TEST",
                "orderTotal", 250.0,
                "items", List.of(),
                "appliedDiscounts", Map.of(),
                "discountPercent", 0.0,
                "freeShipping", false)));

        ExecutionResponse response = executionService.executeSingleRule(1L, request);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getFiredRules()).contains("15% Discount");
    }

    @Test
    void executeAllRules_withNoContainer_returnsNotAvailable() {
        // realManager has no container yet (rebuild not called)
        ExecutionRequest request = new ExecutionRequest();
        request.setFacts(List.of());

        ExecutionResponse response = executionService.executeAllRules(request);

        assertThat(response.isSuccess()).isFalse();
        assertThat(response.getMessage()).contains("No active rules");
    }

    private RuleDefinition buildRule(Long id, String name, String content) {
        return RuleDefinition.builder()
                .id(id)
                .name(name)
                .ruleType(RuleType.DRL)
                .content(content)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
