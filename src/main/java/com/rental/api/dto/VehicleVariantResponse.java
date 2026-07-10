package com.rental.api.dto;

import com.rental.domain.VehicleVariant;

import java.util.UUID;

public record VehicleVariantResponse(UUID id, String code, String name, boolean active) {

    public static VehicleVariantResponse from(VehicleVariant variant) {
        return new VehicleVariantResponse(
                variant.getId(),
                variant.getCode(),
                variant.getName(),
                variant.isActive());
    }
}
