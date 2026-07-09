package com.rental.service;

import com.rental.domain.RentalCriteria;
import com.rental.domain.Reservation;
import com.rental.domain.VehicleType;
import com.rental.exception.InvalidReservationStateException;
import com.rental.exception.ReservationNotFoundException;
import com.rental.pricing.PricingCalculator;
import com.rental.repository.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CarRentalServiceImpl implements CarRentalService {

    private final ReservationRepository reservationRepository;
    private final PricingCalculator pricingCalculator;

    public CarRentalServiceImpl(ReservationRepository reservationRepository, PricingCalculator pricingCalculator) {
        this.reservationRepository = reservationRepository;
        this.pricingCalculator = pricingCalculator;
    }

    @Override
    public Reservation reserve(VehicleType vehicleType, RentalCriteria criteria) {
        var totalPrice = pricingCalculator.calculateTotal(vehicleType, criteria);
        var reservation = new Reservation(
                vehicleType,
                criteria.days(),
                criteria.dailyMileage(),
                criteria.licenseYears(),
                totalPrice);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation modify(UUID reservationId, VehicleType vehicleType, RentalCriteria criteria) {
        var reservation = findActiveReservation(reservationId);
        var totalPrice = pricingCalculator.calculateTotal(vehicleType, criteria);
        reservation.update(
                vehicleType,
                criteria.days(),
                criteria.dailyMileage(),
                criteria.licenseYears(),
                totalPrice);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation cancel(UUID reservationId) {
        var reservation = findActiveReservation(reservationId);
        reservation.cancel();
        return reservationRepository.save(reservation);
    }

    @Override
    public List<PricingCalculator.RentalOption> getOptions(RentalCriteria criteria) {
        return pricingCalculator.getOptions(criteria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservations() {
        return reservationRepository.findAllByOrderByCreatedAtDesc();
    }

    private Reservation findActiveReservation(UUID reservationId) {
        var reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        if (!reservation.isActive()) {
            throw new InvalidReservationStateException("Reservation is not active: " + reservationId);
        }
        return reservation;
    }
}
