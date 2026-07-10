package com.rental.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_category_id", nullable = false)
    private VehicleCategory vehicleCategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_variant_id")
    private VehicleVariant vehicleVariant;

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

    public Reservation(
            User user,
            VehicleCategory vehicleCategory,
            VehicleVariant vehicleVariant,
            int days,
            int dailyMileage,
            int licenseYears,
            BigDecimal totalPrice) {
        this.id = UUID.randomUUID();
        this.user = user;
        this.vehicleCategory = vehicleCategory;
        this.vehicleVariant = vehicleVariant;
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

    public User getUser() {
        return user;
    }

    public VehicleCategory getVehicleCategory() {
        return vehicleCategory;
    }

    public VehicleVariant getVehicleVariant() {
        return vehicleVariant;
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

    public void update(
            VehicleCategory vehicleCategory,
            VehicleVariant vehicleVariant,
            int days,
            int dailyMileage,
            int licenseYears,
            BigDecimal totalPrice) {
        this.vehicleCategory = vehicleCategory;
        this.vehicleVariant = vehicleVariant;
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

    public boolean isOwnedBy(UUID userId) {
        return user.getId().equals(userId);
    }
}
