package com.rental.service;

import com.rental.domain.RentalCriteria;
import com.rental.domain.Reservation;
import com.rental.domain.VehicleType;
import com.rental.domain.VehicleTypeMapper;
import com.rental.exception.CategoryNotFoundException;
import com.rental.exception.InvalidReservationStateException;
import com.rental.exception.ReservationNotFoundException;
import com.rental.pricing.PricingEngine;
import com.rental.repository.ReservationRepository;
import com.rental.repository.VehicleCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class CarRentalServiceImpl implements CarRentalService {

    private final ReservationRepository reservationRepository;
    private final VehicleCategoryRepository vehicleCategoryRepository;
    private final PricingEngine pricingEngine;
    private final CurrentUserService currentUserService;

    public CarRentalServiceImpl(
            ReservationRepository reservationRepository,
            VehicleCategoryRepository vehicleCategoryRepository,
            PricingEngine pricingEngine,
            CurrentUserService currentUserService) {
        this.reservationRepository = reservationRepository;
        this.vehicleCategoryRepository = vehicleCategoryRepository;
        this.pricingEngine = pricingEngine;
        this.currentUserService = currentUserService;
    }

    @Override
    public Reservation reserve(VehicleType vehicleType, RentalCriteria criteria) {
        var user = currentUserService.getCurrentUser();
        var category = requireActiveCategory(vehicleType);
        var totalPrice = pricingEngine.calculateTotal(category, null, criteria);
        var reservation = new Reservation(
                user,
                category,
                null,
                criteria.days(),
                criteria.dailyMileage(),
                criteria.licenseYears(),
                totalPrice);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation modify(UUID reservationId, VehicleType vehicleType, RentalCriteria criteria) {
        var user = currentUserService.getCurrentUser();
        var reservation = findActiveOwnedReservation(reservationId, user.getId());
        var category = requireActiveCategory(vehicleType);
        var totalPrice = pricingEngine.calculateTotal(category, null, criteria);
        reservation.update(
                category,
                null,
                criteria.days(),
                criteria.dailyMileage(),
                criteria.licenseYears(),
                totalPrice);
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation cancel(UUID reservationId) {
        var user = currentUserService.getCurrentUser();
        var reservation = findActiveOwnedReservation(reservationId, user.getId());
        reservation.cancel();
        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PricingEngine.RentalOption> getOptions(RentalCriteria criteria) {
        return pricingEngine.getOptions(criteria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservations() {
        var user = currentUserService.getCurrentUser();
        return reservationRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }

    private Reservation findActiveOwnedReservation(UUID reservationId, UUID userId) {
        var reservation = reservationRepository.findByIdAndUserId(reservationId, userId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        if (!reservation.isActive()) {
            throw new InvalidReservationStateException("Reservation is not active: " + reservationId);
        }
        return reservation;
    }

    private com.rental.domain.VehicleCategory requireActiveCategory(VehicleType vehicleType) {
        var categoryCode = VehicleTypeMapper.toCategoryCode(vehicleType);
        var category = vehicleCategoryRepository.findByCode(categoryCode)
                .orElseThrow(() -> new CategoryNotFoundException(categoryCode));
        if (!category.isActive()) {
            throw new IllegalArgumentException("Vehicle category is inactive: " + categoryCode);
        }
        return category;
    }
}
