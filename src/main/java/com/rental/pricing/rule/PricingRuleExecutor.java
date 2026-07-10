package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;

import java.util.Map;

public interface PricingRuleExecutor {

    PricingRuleType getRuleType();

    void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state);
}
