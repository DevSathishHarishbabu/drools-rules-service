package com.example.rulesservice.service;

import com.example.rulesservice.domain.DocumentRequest;
import com.example.rulesservice.domain.DocumentResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.kie.api.event.rule.AfterMatchFiredEvent;
import org.kie.api.event.rule.DefaultAgendaEventListener;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.StatelessKieSession;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemoDocumentService {

    private final KieContainerManager kieContainerManager;

    /**
     * Evaluates all active rules against a DocumentRequest and returns
     * the accumulated list of required documents.
     */
    public DocumentResult getRequiredDocuments(DocumentRequest request) {
        KieContainer container = kieContainerManager.getKieContainer();
        DocumentResult result = new DocumentResult();

        if (container == null) {
            log.warn("No KieContainer available; returning empty document list");
            return result;
        }

        StatelessKieSession session = container.newStatelessKieSession();
        List<String> firedRules = new ArrayList<>();

        session.addEventListener(new DefaultAgendaEventListener() {
            @Override
            public void afterMatchFired(AfterMatchFiredEvent event) {
                firedRules.add(event.getMatch().getRule().getName());
            }
        });

        session.execute(List.of(request, result));

        log.info("DocumentRequest [country={}, state={}, year={}, age={}] → {} document(s), rules fired: {}",
                request.getCountry(), request.getState(), request.getYear(), request.getAge(),
                result.getRequiredDocuments().size(), firedRules);

        return result;
    }
}
