package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SuvPricingStrategy extends AbstractPricingStrategy {

    private static final int DAILY_RATE = 15;
    private static final double MILEAGE_RATE = 0.50;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.SUV;
    }

    @Override
    public BigDecimal calculateTotal(RentalCriteria criteria) {
        BigDecimal baseAmount = money(DAILY_RATE * criteria.days());
        BigDecimal mileageFee = money(MILEAGE_RATE * criteria.days() * criteria.dailyMileage());
        return baseAmount.add(mileageFee);
    }
}
