package com.rental.pricing.rule;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import com.rental.domain.PricingRule;
import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PricingRuleExecutorRegistry extends AbstractPricingStrategy {

    private final ObjectMapper objectMapper;
    private final Map<PricingRuleType, PricingRuleExecutor> executors;

    public PricingRuleExecutorRegistry(ObjectMapper objectMapper, List<PricingRuleExecutor> executorList) {
        this.objectMapper = objectMapper;
        this.executors = new EnumMap<>(PricingRuleType.class);
        for (PricingRuleExecutor executor : executorList) {
            this.executors.put(executor.getRuleType(), executor);
        }
    }

    public BigDecimal applyRules(List<PricingRule> rules, RentalCriteria criteria) {
        var state = new PricingState();

        for (PricingRule rule : rules) {
            var executor = executors.get(rule.getRuleType());
            if (executor == null) {
                throw new IllegalArgumentException("Unsupported pricing rule type: " + rule.getRuleType());
            }
            executor.apply(parseParameters(rule.getParameters()), criteria, state);
        }

        if (!state.isBaseSet()) {
            throw new IllegalArgumentException("Pricing rules must include a daily rate rule");
        }

        return state.getTotalAmount();
    }

    private Map<String, Object> parseParameters(String parametersJson) {
        try {
            return objectMapper.readValue(parametersJson, new TypeReference<>() {
            });
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid pricing rule parameters: " + parametersJson, exception);
        }
    }

    public static class PricingState {
        private BigDecimal baseAmount = BigDecimal.ZERO;
        private BigDecimal totalAmount = BigDecimal.ZERO;
        private boolean baseSet;

        public BigDecimal getBaseAmount() {
            return baseAmount;
        }

        public BigDecimal getTotalAmount() {
            return totalAmount;
        }

        public boolean isBaseSet() {
            return baseSet;
        }

        public void setBaseAmount(BigDecimal baseAmount) {
            this.baseAmount = baseAmount;
            this.totalAmount = baseAmount;
            this.baseSet = true;
        }

        public void addToTotal(BigDecimal amount) {
            this.totalAmount = this.totalAmount.add(amount);
        }
    }
}
