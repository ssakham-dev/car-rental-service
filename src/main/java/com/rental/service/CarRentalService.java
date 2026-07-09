package com.rental.service;

import com.rental.domain.RentalCriteria;
import com.rental.domain.Reservation;
import com.rental.domain.VehicleType;
import com.rental.pricing.PricingCalculator;

import java.util.List;
import java.util.UUID;

public interface CarRentalService {

    Reservation reserve(VehicleType vehicleType, RentalCriteria criteria);

    Reservation modify(UUID reservationId, VehicleType vehicleType, RentalCriteria criteria);

    Reservation cancel(UUID reservationId);

    List<PricingCalculator.RentalOption> getOptions(RentalCriteria criteria);

    List<Reservation> getReservations();
}
