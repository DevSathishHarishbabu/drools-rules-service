package com.example.rulesservice.seed;

import com.example.rulesservice.entity.RuleDefinition;
import com.example.rulesservice.enums.RuleType;
import com.example.rulesservice.repository.RuleDefinitionRepository;
import com.example.rulesservice.service.DecisionTableConverter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
@Order(1)
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements ApplicationRunner {

    private final RuleDefinitionRepository repository;
    private final DecisionTableConverter decisionTableConverter;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedDrlRule();
        seedDecisionTable();
        seedDocumentRules();
        seedDocumentCsvTable();
        log.info("DataSeeder: seeding complete ({} rules in DB)", repository.count());
    }

    private void seedDrlRule() {
        if (repository.existsByName("Order Discount Rules")) {
            log.info("DataSeeder: 'Order Discount Rules' already exists, skipping");
            return;
        }

        try {
            ClassPathResource resource = new ClassPathResource("seeds/order-discount.drl");
            String drlContent;
            try (InputStream is = resource.getInputStream()) {
                drlContent = StreamUtils.copyToString(is, StandardCharsets.UTF_8);
            }

            RuleDefinition rule = RuleDefinition.builder()
                    .name("Order Discount Rules")
                    .description("Core order discount rules: volume discounts, tier bonuses, free shipping")
                    .ruleType(RuleType.DRL)
                    .content(drlContent)
                    .active(true)
                    .build();

            repository.save(rule);
            log.info("DataSeeder: seeded DRL rule 'Order Discount Rules'");
        } catch (IOException e) {
            log.error("DataSeeder: failed to load order-discount.drl", e);
        }
    }

    private void seedDocumentRules() {
        if (repository.existsByName("Required Documents Rules")) {
            log.info("DataSeeder: 'Required Documents Rules' already exists, skipping");
            return;
        }

        try {
            ClassPathResource resource = new ClassPathResource("seeds/required-documents.drl");
            String drlContent;
            try (InputStream is = resource.getInputStream()) {
                drlContent = StreamUtils.copyToString(is, StandardCharsets.UTF_8);
            }

            RuleDefinition rule = RuleDefinition.builder()
                    .name("Required Documents Rules")
                    .description("Returns required documents based on Country, State, Year and Age")
                    .ruleType(RuleType.DRL)
                    .content(drlContent)
                    .active(true)
                    .build();

            repository.save(rule);
            log.info("DataSeeder: seeded DRL rule 'Required Documents Rules'");
        } catch (IOException e) {
            log.error("DataSeeder: failed to load required-documents.drl", e);
        }
    }

    private void seedDecisionTable() {
        if (repository.existsByName("Order Discount Table")) {
            log.info("DataSeeder: 'Order Discount Table' already exists, skipping");
            return;
        }

        ClassPathResource resource = new ClassPathResource("seeds/order-discount-table.xlsx");
        if (!resource.exists()) {
            log.info("DataSeeder: no order-discount-table.xlsx found in seeds/, skipping decision table seed");
            return;
        }

        try {
            byte[] bytes;
            try (InputStream is = resource.getInputStream()) {
                bytes = StreamUtils.copyToByteArray(is);
            }

            String base64Content = decisionTableConverter.encodeToBase64(bytes);

            // Seed as INACTIVE to avoid conflicts with the DRL seed
            RuleDefinition rule = RuleDefinition.builder()
                    .name("Order Discount Table")
                    .description("Decision table version of order discounts (inactive by default)")
                    .ruleType(RuleType.DECISION_TABLE)
                    .content(base64Content)
                    .originalFileName("order-discount-table.xlsx")
                    .active(false)
                    .build();

            repository.save(rule);
            log.info("DataSeeder: seeded decision table 'Order Discount Table' (inactive)");
        } catch (IOException e) {
            log.error("DataSeeder: failed to load order-discount-table.xlsx", e);
        }
    }

    private void seedDocumentCsvTable() {
        if (repository.existsByName("Required Documents CSV Table")) {
            log.info("DataSeeder: 'Required Documents CSV Table' already exists, skipping");
            return;
        }

        ClassPathResource resource = new ClassPathResource("seeds/required-documents.csv");
        if (!resource.exists()) {
            log.info("DataSeeder: no required-documents.csv found, skipping");
            return;
        }

        try {
            byte[] bytes;
            try (InputStream is = resource.getInputStream()) {
                bytes = StreamUtils.copyToByteArray(is);
            }

            String base64Content = decisionTableConverter.encodeToBase64(bytes);

            // Seeded as INACTIVE — activate via PATCH /api/rules/{id}/toggle
            // after disabling the DRL version to avoid duplication
            RuleDefinition rule = RuleDefinition.builder()
                    .name("Required Documents CSV Table")
                    .description("CSV decision table: required documents by Country, State, Year, Age (inactive by default)")
                    .ruleType(RuleType.DECISION_TABLE)
                    .content(base64Content)
                    .originalFileName("required-documents.csv")
                    .active(false)
                    .build();

            repository.save(rule);
            log.info("DataSeeder: seeded CSV decision table 'Required Documents CSV Table' (inactive)");
        } catch (IOException e) {
            log.error("DataSeeder: failed to load required-documents.csv", e);
        }
    }
}
