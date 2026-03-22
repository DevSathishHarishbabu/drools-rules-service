package com.example.rulesservice.service;

import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.exception.RuleCompilationException;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.KieServices;
import org.kie.api.builder.KieBuilder;
import org.kie.api.builder.KieFileSystem;
import org.kie.api.builder.Message;
import org.kie.api.builder.Results;
import org.kie.api.runtime.KieContainer;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

@Service
@Order(2)
@RequiredArgsConstructor
@Slf4j
public class KieContainerManager implements ApplicationRunner {

    private final RuleDefinitionRepository ruleDefinitionRepository;
    private final DecisionTableConverter decisionTableConverter;

    private volatile KieContainer kieContainer;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    @Override
    public void run(ApplicationArguments args) {
        log.info("KieContainerManager: building initial KieContainer...");
        rebuild();
    }

    /**
     * Rebuilds the KieContainer from all active rules in the database.
     * Atomically swaps the container on success; throws on compilation errors.
     */
    public void rebuild() {
        List<RuleDefinition> activeRules = ruleDefinitionRepository.findByActiveTrue();
        log.info("Rebuilding KieContainer with {} active rule(s)", activeRules.size());

        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        for (RuleDefinition rule : activeRules) {
            String drlContent = resolveDrl(rule);
            String path = "src/main/resources/rules/" + sanitizeName(rule.getName()) + ".drl";
            kfs.write(path, drlContent);
            log.debug("Added rule '{}' to KieFileSystem at {}", rule.getName(), path);
        }

        KieBuilder kieBuilder = ks.newKieBuilder(kfs);
        kieBuilder.buildAll();
        Results results = kieBuilder.getResults();

        if (results.hasMessages(Message.Level.ERROR)) {
            String errors = results.getMessages(Message.Level.ERROR).stream()
                    .map(m -> m.getPath() + " - " + m.getText())
                    .reduce("", (a, b) -> a + "\n" + b);
            throw new RuleCompilationException("Rule compilation failed:" + errors);
        }

        KieContainer newContainer = ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
        KieContainer old;

        lock.writeLock().lock();
        try {
            old = this.kieContainer;
            this.kieContainer = newContainer;
        } finally {
            lock.writeLock().unlock();
        }

        if (old != null) {
            old.dispose();
        }
        log.info("KieContainer rebuilt successfully with {} rule(s)", activeRules.size());
    }

    /**
     * Returns the current KieContainer under read lock.
     */
    public KieContainer getKieContainer() {
        lock.readLock().lock();
        try {
            return kieContainer;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Builds a throwaway KieContainer for a single rule (used in per-rule execution).
     */
    public KieContainer buildSingleRuleContainer(RuleDefinition rule) {
        KieServices ks = KieServices.Factory.get();
        KieFileSystem kfs = ks.newKieFileSystem();

        String drlContent = resolveDrl(rule);
        String path = "src/main/resources/rules/single-" + sanitizeName(rule.getName()) + ".drl";
        kfs.write(path, drlContent);

        KieBuilder kieBuilder = ks.newKieBuilder(kfs);
        kieBuilder.buildAll();
        Results results = kieBuilder.getResults();

        if (results.hasMessages(Message.Level.ERROR)) {
            String errors = results.getMessages(Message.Level.ERROR).stream()
                    .map(m -> m.getPath() + " - " + m.getText())
                    .reduce("", (a, b) -> a + "\n" + b);
            throw new RuleCompilationException("Rule compilation failed:" + errors);
        }

        return ks.newKieContainer(ks.getRepository().getDefaultReleaseId());
    }

    private String resolveDrl(RuleDefinition rule) {
        if (rule.getRuleType() == RuleType.DECISION_TABLE) {
            return decisionTableConverter.convertToDrl(rule.getContent(), rule.getOriginalFileName());
        }
        return rule.getContent();
    }

    private String sanitizeName(String name) {
        return name.replaceAll("[^a-zA-Z0-9_-]", "_");
    }

    @PreDestroy
    public void dispose() {
        lock.readLock().lock();
        try {
            if (kieContainer != null) {
                kieContainer.dispose();
            }
        } finally {
            lock.readLock().unlock();
        }
    }
}
