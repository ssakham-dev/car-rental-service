package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class PickupTruckPricingStrategy extends AbstractPricingStrategy {

    private static final int DAILY_RATE = 30;
    private static final int LICENSE_EXPERIENCE_THRESHOLD_YEARS = 3;
    private static final int SURCHARGE_PERCENT = 10;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.PICKUP_TRUCK;
    }

    @Override
    public BigDecimal calculateTotal(RentalCriteria criteria) {
        BigDecimal baseAmount = money(DAILY_RATE * criteria.days());
        if (criteria.licenseYears() < LICENSE_EXPERIENCE_THRESHOLD_YEARS) {
            return baseAmount.add(percentageOf(baseAmount, SURCHARGE_PERCENT));
        }
        return baseAmount;
    }
}
