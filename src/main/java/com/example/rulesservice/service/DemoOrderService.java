package com.example.rulesservice.service;

import com.example.rulesservice.domain.Customer;
import com.example.rulesservice.domain.Order;
import com.example.rulesservice.domain.OrderItem;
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
public class DemoOrderService {

    private final KieContainerManager kieContainerManager;

    /**
     * Applies all active discount rules to the given Order.
     * Returns the Order with discountPercent and freeShipping populated.
     */
    public Order applyDiscounts(Order order) {
        order.calculateTotal();

        KieContainer container = kieContainerManager.getKieContainer();
        if (container == null) {
            log.warn("No KieContainer available; skipping rule execution");
            return order;
        }

        StatelessKieSession session = container.newStatelessKieSession();
        List<String> firedRules = new ArrayList<>();

        session.addEventListener(new DefaultAgendaEventListener() {
            @Override
            public void afterMatchFired(AfterMatchFiredEvent event) {
                firedRules.add(event.getMatch().getRule().getName());
            }
        });

        List<Object> facts = new ArrayList<>();
        facts.add(order);
        if (order.getCustomer() != null) {
            facts.add(order.getCustomer());
        }
        if (order.getItems() != null) {
            facts.addAll(order.getItems());
        }

        session.execute(facts);

        log.info("Order '{}': total={}, discount={}%, freeShipping={}, fired={}",
                order.getOrderId(), order.getOrderTotal(),
                order.getDiscountPercent(), order.isFreeShipping(), firedRules);

        return order;
    }
}
