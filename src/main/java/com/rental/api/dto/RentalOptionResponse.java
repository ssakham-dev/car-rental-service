package com.rental.api.dto;

import com.rental.domain.VehicleType;
import com.rental.pricing.PricingCalculator;

import java.math.BigDecimal;

public record RentalOptionResponse(
        VehicleType vehicleType,
        BigDecimal totalPrice) {

    public static RentalOptionResponse from(PricingCalculator.RentalOption option) {
        return new RentalOptionResponse(option.vehicleType(), option.totalPrice());
    }
}
