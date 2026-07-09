package com.rental.domain;

public record RentalCriteria(int days, int dailyMileage, int licenseYears) {

    public RentalCriteria {
        if (days <= 0) {
            throw new IllegalArgumentException("Rental days must be greater than zero");
        }
        if (dailyMileage < 0) {
            throw new IllegalArgumentException("Daily mileage cannot be negative");
        }
        if (licenseYears < 0) {
            throw new IllegalArgumentException("License years cannot be negative");
        }
    }
}
