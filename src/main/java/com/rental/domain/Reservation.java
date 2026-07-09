package com.rental.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "reservations")
public class Reservation {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 20)
    private VehicleType vehicleType;

    @Column(nullable = false)
    private int days;

    @Column(name = "daily_mileage", nullable = false)
    private int dailyMileage;

    @Column(name = "license_years", nullable = false)
    private int licenseYears;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Reservation() {
    }

    public Reservation(VehicleType vehicleType, int days, int dailyMileage, int licenseYears, BigDecimal totalPrice) {
        this.id = UUID.randomUUID();
        this.vehicleType = vehicleType;
        this.days = days;
        this.dailyMileage = dailyMileage;
        this.licenseYears = licenseYears;
        this.totalPrice = totalPrice;
        this.status = ReservationStatus.ACTIVE;
    }

    @PrePersist
    void onCreate() {
        var now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public int getDays() {
        return days;
    }

    public int getDailyMileage() {
        return dailyMileage;
    }

    public int getLicenseYears() {
        return licenseYears;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public ReservationStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void update(VehicleType vehicleType, int days, int dailyMileage, int licenseYears, BigDecimal totalPrice) {
        this.vehicleType = vehicleType;
        this.days = days;
        this.dailyMileage = dailyMileage;
        this.licenseYears = licenseYears;
        this.totalPrice = totalPrice;
    }

    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
    }

    public boolean isActive() {
        return status == ReservationStatus.ACTIVE;
    }
}
