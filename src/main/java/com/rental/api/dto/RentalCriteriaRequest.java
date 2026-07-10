package com.rental.api.dto;

import com.rental.domain.RentalCriteria;

public record RentalCriteriaRequest(
        int days,
        int dailyMileage,
        int licenseYears) {

    public RentalCriteria toDomain() {
        return new RentalCriteria(days, dailyMileage, licenseYears);
    }
}
