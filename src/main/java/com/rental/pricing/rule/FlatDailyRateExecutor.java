package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class FlatDailyRateExecutor extends AbstractPricingStrategy implements PricingRuleExecutor {

    @Override
    public PricingRuleType getRuleType() {
        return PricingRuleType.FLAT_DAILY_RATE;
    }

    @Override
    public void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state) {
        int rate = intValue(parameters.get("rate"));
        state.setBaseAmount(money(rate * criteria.days()));
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected numeric parameter value");
    }
}
