package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SedanPricingStrategy extends AbstractPricingStrategy {

    private static final int SHORT_TERM_THRESHOLD_DAYS = 10;
    private static final int SHORT_TERM_DAILY_RATE = 20;
    private static final int LONG_TERM_DAILY_RATE = 15;

    @Override
    public VehicleType getVehicleType() {
        return VehicleType.SEDAN;
    }

    @Override
    public BigDecimal calculateTotal(RentalCriteria criteria) {
        int dailyRate = criteria.days() < SHORT_TERM_THRESHOLD_DAYS
                ? SHORT_TERM_DAILY_RATE
                : LONG_TERM_DAILY_RATE;
        return money(dailyRate * criteria.days());
    }
}
