package com.rental.domain;

public final class VehicleTypeMapper {

    private VehicleTypeMapper() {
    }

    public static VehicleType fromCategoryCode(String code) {
        return VehicleType.valueOf(code);
    }

    public static String toCategoryCode(VehicleType vehicleType) {
        return vehicleType.name();
    }
}
