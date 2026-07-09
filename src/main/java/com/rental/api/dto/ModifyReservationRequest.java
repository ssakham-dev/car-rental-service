package com.rental.api.dto;

import com.rental.domain.VehicleType;

public record ModifyReservationRequest(
        VehicleType vehicleType,
        int days,
        int dailyMileage,
        int licenseYears) {
}
