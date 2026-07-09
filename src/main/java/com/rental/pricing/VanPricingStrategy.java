package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class VanPricingStrategy extends AbstractPricingStrategy {

    private static final int DAILY_RATE = 22;
    private static final int CLEANING_FEE_PERCENT = 10;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.VAN;
    }

    @Override
    public BigDecimal calculateTotal(RentalCriteria criteria) {
        BigDecimal baseAmount = money(DAILY_RATE * criteria.days());
        BigDecimal cleaningFee = percentageOf(baseAmount, CLEANING_FEE_PERCENT);
        return baseAmount.add(cleaningFee);
    }
}
