package com.rental.api.dto;

import com.rental.domain.VehicleType;
import com.rental.pricing.PricingEngine;

import java.math.BigDecimal;

public record RentalOptionResponse(
        VehicleType vehicleType,
        BigDecimal totalPrice) {

    public static RentalOptionResponse from(PricingEngine.RentalOption option) {
        return new RentalOptionResponse(option.vehicleType(), option.totalPrice());
    }
}
