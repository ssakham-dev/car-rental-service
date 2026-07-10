package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class MileageSurchargeExecutor extends AbstractPricingStrategy implements PricingRuleExecutor {

    @Override
    public PricingRuleType getRuleType() {
        return PricingRuleType.MILEAGE_SURCHARGE;
    }

    @Override
    public void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state) {
        double ratePerMile = doubleValue(parameters.get("ratePerMile"));
        var mileageFee = money(ratePerMile * criteria.days() * criteria.dailyMileage());
        state.addToTotal(mileageFee);
    }

    private double doubleValue(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        throw new IllegalArgumentException("Expected numeric parameter value");
    }
}
