package com.rental.pricing.strategy;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleCategory;
import com.rental.domain.VehicleVariant;

import java.math.BigDecimal;

public interface PricingStrategy {

    PricingStrategyType getStrategyType();

    BigDecimal calculateTotal(VehicleCategory category, VehicleVariant variant, RentalCriteria criteria);

    enum PricingStrategyType {
        RULE_BASED
    }
}
