package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;

import java.math.BigDecimal;
import java.math.RoundingMode;

abstract class AbstractPricingStrategy implements PricingStrategy {

    protected static final int MONEY_SCALE = 2;

    protected BigDecimal money(int amount) {
        return BigDecimal.valueOf(amount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    protected BigDecimal money(double amount) {
        return BigDecimal.valueOf(amount).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    protected BigDecimal percentageOf(BigDecimal amount, int percent) {
        return amount.multiply(money(percent))
                .divide(money(100), MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
