package com.rental.api;

import com.rental.api.dto.ModifyReservationRequest;
import com.rental.api.dto.RentalCriteriaRequest;
import com.rental.api.dto.RentalOptionResponse;
import com.rental.api.dto.ReservationResponse;
import com.rental.api.dto.ReserveRequest;
import com.rental.service.CarRentalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
public class CarRentalController {

    private final CarRentalService carRentalService;

    public CarRentalController(CarRentalService carRentalService) {
        this.carRentalService = carRentalService;
    }

    @GetMapping
    public List<ReservationResponse> getReservations() {
        return carRentalService.getReservations().stream()
                .map(ReservationResponse::from)
                .toList();
    }

    @PostMapping
    public ReservationResponse reserve(@RequestBody ReserveRequest request) {
        var criteria = new RentalCriteriaRequest(
                request.days(),
                request.dailyMileage(),
                request.licenseYears()).toDomain();
        var reservation = carRentalService.reserve(request.vehicleType(), criteria);
        return ReservationResponse.from(reservation);
    }

    @PutMapping("/{reservationId}")
    public ReservationResponse modify(
            @PathVariable UUID reservationId,
            @RequestBody ModifyReservationRequest request) {
        var criteria = new RentalCriteriaRequest(
                request.days(),
                request.dailyMileage(),
                request.licenseYears()).toDomain();
        var reservation = carRentalService.modify(reservationId, request.vehicleType(), criteria);
        return ReservationResponse.from(reservation);
    }

    @PostMapping("/{reservationId}/cancel")
    public ReservationResponse cancel(@PathVariable UUID reservationId) {
        var reservation = carRentalService.cancel(reservationId);
        return ReservationResponse.from(reservation);
    }

    @GetMapping("/options")
    public List<RentalOptionResponse> getOptions(RentalCriteriaRequest request) {
        return carRentalService.getOptions(request.toDomain()).stream()
                .map(RentalOptionResponse::from)
                .toList();
    }
}
