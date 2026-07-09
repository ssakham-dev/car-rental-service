package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;

import java.math.BigDecimal;

public interface PricingStrategy {

    VehicleType getVehicleType();

    BigDecimal calculateTotal(RentalCriteria criteria);
}
