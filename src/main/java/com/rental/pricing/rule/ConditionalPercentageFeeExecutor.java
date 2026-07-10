package com.rental.pricing.rule;

import com.rental.domain.PricingRuleType;
import com.rental.domain.RentalCriteria;
import com.rental.pricing.AbstractPricingStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ConditionalPercentageFeeExecutor extends AbstractPricingStrategy implements PricingRuleExecutor {

    @Override
    public PricingRuleType getRuleType() {
        return PricingRuleType.CONDITIONAL_PERCENTAGE_FEE;
    }

    @Override
    public void apply(
            Map<String, Object> parameters,
            RentalCriteria criteria,
            PricingRuleExecutorRegistry.PricingState state) {
        int percent = intValue(parameters.get("percent"));
        String condition = stringValue(parameters.get("condition"));
        if (conditionMet(condition, intValue(parameters.get("threshold")), criteria)) {
            state.addToTotal(percentageOf(state.getBaseAmount(), percent));
        }
    }

    private boolean conditionMet(String condition, int threshold, RentalCriteria criteria) {
        return switch (condition) {
            case "LICENSE_YEARS_LT" -> criteria.licenseYears() < threshold;
            default -> throw new IllegalArgumentException("Unsupported pricing condition: " + condition);
        };
    }

    private int intValue(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        throw new IllegalArgumentException("Expected numeric parameter value");
    }

    private String stringValue(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("Expected string parameter value");
        }
        return value.toString();
    }
}
