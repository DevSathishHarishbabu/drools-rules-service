package com.example.rulesservice.service;

import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.exception.RuleCompilationException;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.kie.api.runtime.KieContainer;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KieContainerManagerTest {

    @Mock
    private RuleDefinitionRepository repository;

    private DecisionTableConverter decisionTableConverter;
    private KieContainerManager manager;

    private static final String VALID_DRL =
        "package com.example.rulesservice.rules;\n" +
        "import com.example.rulesservice.domain.Order;\n" +
        "rule \"Test Rule\"\n" +
        "  when $o: Order(orderTotal > 0)\n" +
        "  then System.out.println(\"fired\");\n" +
        "end\n";

    private static final String INVALID_DRL =
        "package com.example.rulesservice.rules;\n" +
        "this is not valid drools syntax !!!\n";

    @BeforeEach
    void setUp() {
        decisionTableConverter = new DecisionTableConverter();
        manager = new KieContainerManager(repository, decisionTableConverter);
    }

    @Test
    void rebuild_withValidDrl_createsContainer() {
        RuleDefinition rule = buildRule("Test Rule", VALID_DRL);
        when(repository.findByActiveTrue()).thenReturn(List.of(rule));

        manager.rebuild();

        KieContainer container = manager.getKieContainer();
        assertThat(container).isNotNull();
    }

    @Test
    void rebuild_withNoActiveRules_createsEmptyContainer() {
        when(repository.findByActiveTrue()).thenReturn(List.of());

        manager.rebuild();

        KieContainer container = manager.getKieContainer();
        assertThat(container).isNotNull();
    }

    @Test
    void rebuild_withInvalidDrl_throwsRuleCompilationException() {
        RuleDefinition rule = buildRule("Bad Rule", INVALID_DRL);
        when(repository.findByActiveTrue()).thenReturn(List.of(rule));

        assertThatThrownBy(() -> manager.rebuild())
                .isInstanceOf(RuleCompilationException.class);
    }

    @Test
    void buildSingleRuleContainer_withValidDrl_returnsContainer() {
        RuleDefinition rule = buildRule("Single Rule", VALID_DRL);

        KieContainer container = manager.buildSingleRuleContainer(rule);
        assertThat(container).isNotNull();
        container.dispose();
    }

    private RuleDefinition buildRule(String name, String content) {
        return RuleDefinition.builder()
                .id(1L)
                .name(name)
                .ruleType(RuleType.DRL)
                .content(content)
                .active(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}
