package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PercentageFeeExecutor extends AbstractPricingStrategy implements PricingRuleExecutor {

    @Override
    public PricingRuleType getRuleType() {
        return PricingRuleType.PERCENTAGE_FEE;
    }

    @Override
    public void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state) {
        int percent = intValue(parameters.get("percent"));
        state.addToTotal(percentageOf(state.getBaseAmount(), percent));
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected numeric parameter value");
    }
}
