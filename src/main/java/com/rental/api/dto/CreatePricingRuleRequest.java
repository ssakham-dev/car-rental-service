package com.rental.api.dto;

import com.rental.domain.PricingRule;
import com.rental.domain.PricingRuleType;
import com.rental.domain.RuleTargetType;

import java.util.UUID;

public record CreatePricingRuleRequest(
        RuleTargetType targetType,
        UUID targetId,
        PricingRuleType ruleType,
        String parameters,
        int priority) {
}
