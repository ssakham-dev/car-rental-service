package com.rental.service;

import com.rental.domain.RentalCriteria;
import com.rental.domain.ReservationStatus;
import com.rental.domain.VehicleType;
import com.rental.domain.VehicleTypeMapper;
import com.rental.exception.InvalidReservationStateException;
import com.rental.exception.ReservationNotFoundException;
import com.rental.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CarRentalServiceImplTest {

    @Autowired
    private CarRentalService carRentalService;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void authenticateDemoUser() {
        var user = userRepository.findByEmail("demo@rental.com").orElseThrow();
        var authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @Test
    void reserveCreatesActiveReservationWithCalculatedPrice() {
        var reservation = carRentalService.reserve(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));

        assertEquals(VehicleType.SEDAN, VehicleTypeMapper.fromCategoryCode(reservation.getVehicleCategory().getCode()));
        assertEquals(ReservationStatus.ACTIVE, reservation.getStatus());
        assertEquals(new BigDecimal("100.00"), reservation.getTotalPrice());
    }

    @Test
    void modifyUpdatesReservationDetailsAndPrice() {
        var reservation = carRentalService.reserve(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));

        var modified = carRentalService.modify(
                reservation.getId(),
                VehicleType.VAN,
                new RentalCriteria(5, 0, 5));

        assertEquals(VehicleType.VAN, VehicleTypeMapper.fromCategoryCode(modified.getVehicleCategory().getCode()));
        assertEquals(new BigDecimal("121.00"), modified.getTotalPrice());
    }

    @Test
    void cancelMarksReservationAsCancelled() {
        var reservation = carRentalService.reserve(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));

        var cancelled = carRentalService.cancel(reservation.getId());

        assertEquals(ReservationStatus.CANCELLED, cancelled.getStatus());
    }

    @Test
    void cancelThrowsWhenReservationAlreadyCancelled() {
        var reservation = carRentalService.reserve(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));
        carRentalService.cancel(reservation.getId());

        assertThrows(
                InvalidReservationStateException.class,
                () -> carRentalService.cancel(reservation.getId()));
    }

    @Test
    void modifyThrowsWhenReservationNotFound() {
        assertThrows(
                ReservationNotFoundException.class,
                () -> carRentalService.modify(
                        UUID.randomUUID(),
                        VehicleType.SEDAN,
                        new RentalCriteria(5, 0, 5)));
    }

    @Test
    void getOptionsReturnsSortedRentalOptions() {
        var options = carRentalService.getOptions(new RentalCriteria(5, 50, 5));

        assertEquals(4, options.size());
        assertEquals(VehicleType.SEDAN, options.get(0).vehicleType());
    }

    @Test
    void getReservationsReturnsOnlyCurrentUserReservationsNewestFirst() {
        var first = carRentalService.reserve(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));
        var second = carRentalService.reserve(VehicleType.VAN, new RentalCriteria(3, 0, 5));

        var reservations = carRentalService.getReservations();

        assertEquals(2, reservations.size());
        assertEquals(second.getId(), reservations.get(0).getId());
        assertEquals(first.getId(), reservations.get(1).getId());
    }
}
