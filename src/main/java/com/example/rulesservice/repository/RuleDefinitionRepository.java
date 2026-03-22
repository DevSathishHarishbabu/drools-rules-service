package com.example.rulesservice.repository;

import com.example.rulesservice.entity.RuleDefinition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RuleDefinitionRepository extends JpaRepository<RuleDefinition, Long> {

    List<RuleDefinition> findByActiveTrue();

    Optional<RuleDefinition> findByName(String name);

    boolean existsByName(String name);
}
