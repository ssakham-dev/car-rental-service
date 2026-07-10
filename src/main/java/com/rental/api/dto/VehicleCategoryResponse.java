package com.rental.api.dto;

import com.rental.domain.VehicleCategory;

import java.util.UUID;

public record VehicleCategoryResponse(UUID id, String code, String name, String description, boolean active) {

    public static VehicleCategoryResponse from(VehicleCategory category) {
        return new VehicleCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getDescription(),
                category.isActive());
    }
}
