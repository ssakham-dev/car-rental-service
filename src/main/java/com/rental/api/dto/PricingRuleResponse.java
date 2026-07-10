package com.rental.api.dto;

import com.rental.domain.PricingRule;

import java.util.UUID;

public record PricingRuleResponse(
        UUID id,
        String targetType,
        UUID targetId,
        String ruleType,
        String parameters,
        int priority,
        boolean active) {

    public static PricingRuleResponse from(PricingRule rule) {
        return new PricingRuleResponse(
                rule.getId(),
                rule.getTargetType().name(),
                rule.getTargetId(),
                rule.getRuleType().name(),
                rule.getParameters(),
                rule.getPriority(),
                rule.isActive());
    }
}
