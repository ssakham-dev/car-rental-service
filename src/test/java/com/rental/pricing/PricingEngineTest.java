package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import com.rental.repository.VehicleCategoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PricingEngineTest {

    @Autowired
    private PricingEngine pricingEngine;

    @Autowired
    private VehicleCategoryRepository vehicleCategoryRepository;

    @Test
    void sedanShortTermUsesHigherDailyRate() {
        var category = vehicleCategoryRepository.findByCode("SEDAN").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(5, 0, 5));
        assertEquals(new BigDecimal("100.00"), total);
    }

    @Test
    void sedanLongTermUsesDiscountedDailyRate() {
        var category = vehicleCategoryRepository.findByCode("SEDAN").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(10, 0, 5));
        assertEquals(new BigDecimal("150.00"), total);
    }

    @Test
    void vanIncludesCleaningFee() {
        var category = vehicleCategoryRepository.findByCode("VAN").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(5, 0, 5));
        assertEquals(new BigDecimal("121.00"), total);
    }

    @Test
    void suvIncludesMileageFee() {
        var category = vehicleCategoryRepository.findByCode("SUV").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(5, 100, 5));
        assertEquals(new BigDecimal("325.00"), total);
    }

    @Test
    void pickupTruckAppliesSurchargeForInexperiencedDrivers() {
        var category = vehicleCategoryRepository.findByCode("PICKUP_TRUCK").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(5, 0, 2));
        assertEquals(new BigDecimal("165.00"), total);
    }

    @Test
    void pickupTruckDoesNotApplySurchargeForExperiencedDrivers() {
        var category = vehicleCategoryRepository.findByCode("PICKUP_TRUCK").orElseThrow();
        var total = pricingEngine.calculateTotal(category, null, new RentalCriteria(5, 0, 3));
        assertEquals(new BigDecimal("150.00"), total);
    }

    @Test
    void getOptionsReturnsAllVehicleTypesSortedByPrice() {
        var options = pricingEngine.getOptions(new RentalCriteria(5, 50, 5));

        assertEquals(4, options.size());
        assertEquals(VehicleType.SEDAN, options.get(0).vehicleType());
        assertEquals(VehicleType.VAN, options.get(1).vehicleType());
        assertEquals(VehicleType.PICKUP_TRUCK, options.get(2).vehicleType());
        assertEquals(VehicleType.SUV, options.get(3).vehicleType());
    }
}
