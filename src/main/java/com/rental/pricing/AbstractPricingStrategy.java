package com.rental.pricing;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class AbstractPricingStrategy {

    protected BigDecimal money(int amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    protected BigDecimal money(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    protected BigDecimal percentageOf(BigDecimal amount, int percent) {
        return amount.multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
