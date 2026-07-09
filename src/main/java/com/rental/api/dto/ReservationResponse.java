package com.rental.api.dto;

import com.rental.domain.Reservation;
import com.rental.domain.ReservationStatus;
import com.rental.domain.VehicleType;

import java.math.BigDecimal;
import java.util.UUID;

public record ReservationResponse(
        UUID id,
        VehicleType vehicleType,
        int days,
        int dailyMileage,
        int licenseYears,
        BigDecimal totalPrice,
        ReservationStatus status) {

    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getVehicleType(),
                reservation.getDays(),
                reservation.getDailyMileage(),
                reservation.getLicenseYears(),
                reservation.getTotalPrice(),
                reservation.getStatus());
    }
}
