package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class TieredDailyRateExecutor extends AbstractPricingStrategy implements PricingRuleExecutor {

    @Override
    public PricingRuleType getRuleType() {
        return PricingRuleType.TIERED_DAILY_RATE;
    }

    @Override
    public void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state) {
        int thresholdDays = intValue(parameters.get("thresholdDays"));
        int shortRate = intValue(parameters.get("shortRate"));
        int longRate = intValue(parameters.get("longRate"));
        int dailyRate = criteria.days() < thresholdDays ? shortRate : longRate;
        state.setBaseAmount(money(dailyRate * criteria.days()));
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected numeric parameter value");
    }
}
