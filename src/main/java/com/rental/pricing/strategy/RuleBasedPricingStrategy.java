package com.rental.pricing.strategy;

import com.rental.domain.PricingRule;
import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.domain.RuleTargetType;
import com.rental.domain.VehicleCategory;
import com.rental.domain.VehicleVariant;
import com.rental.pricing.rule.PricingRuleExecutorRegistry;
import com.rental.repository.PricingRuleRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

@Component
public class RuleBasedPricingStrategy implements com.rental.pricing.strategy.PricingStrategy {

    private final PricingRuleRepository pricingRuleRepository;
    private final PricingRuleExecutorRegistry ruleExecutorRegistry;

    public RuleBasedPricingStrategy(
            PricingRuleRepository pricingRuleRepository,
            PricingRuleExecutorRegistry ruleExecutorRegistry) {
        this.pricingRuleRepository = pricingRuleRepository;
        this.ruleExecutorRegistry = ruleExecutorRegistry;
    }

    @Override
    public PricingStrategyType getStrategyType() {
        return PricingStrategyType.RULE_BASED;
    }

    @Override
    public BigDecimal calculateTotal(VehicleCategory category, VehicleVariant variant, RentalCriteria criteria) {
        var rules = resolveRules(category.getId(), variant == null ? null : variant.getId());
        return ruleExecutorRegistry.applyRules(rules, criteria);
    }

    public List<PricingRule> resolveRules(UUID categoryId, UUID variantId) {
        var categoryRules = activeRules(RuleTargetType.CATEGORY, categoryId);
        if (variantId == null) {
            return categoryRules;
        }

        var variantRules = activeRules(RuleTargetType.VARIANT, variantId);
        var merged = new LinkedHashMap<PricingRuleType, PricingRule>();
        for (PricingRule rule : categoryRules) {
            merged.put(rule.getRuleType(), rule);
        }
        for (PricingRule rule : variantRules) {
            merged.put(rule.getRuleType(), rule);
        }

        return merged.values().stream()
                .sorted(Comparator.comparingInt(PricingRule::getPriority))
                .toList();
    }

    private List<PricingRule> activeRules(RuleTargetType targetType, UUID targetId) {
        var today = LocalDate.now();
        return pricingRuleRepository
                .findByTargetTypeAndTargetIdAndActiveTrueOrderByPriorityAsc(targetType, targetId)
                .stream()
                .filter(rule -> isEffective(rule, today))
                .toList();
    }

    private boolean isEffective(PricingRule rule, LocalDate today) {
        if (rule.getEffectiveFrom() != null && today.isBefore(rule.getEffectiveFrom())) {
            return false;
        }
        if (rule.getEffectiveTo() != null && today.isAfter(rule.getEffectiveTo())) {
            return false;
        }
        return true;
    }
}
