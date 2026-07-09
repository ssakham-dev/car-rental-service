package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingCalculatorTest {

    private PricingCalculator pricingCalculator;

    @BeforeEach
    void setUp() {
        pricingCalculator = new PricingCalculator(List.of(
                new SedanPricingStrategy(),
                new VanPricingStrategy(),
                new SuvPricingStrategy(),
                new PickupTruckPricingStrategy()));
    }

    @Test
    void sedanShortTermUsesHigherDailyRate() {
        var total = pricingCalculator.calculateTotal(VehicleType.SEDAN, new RentalCriteria(5, 0, 5));
        assertEquals(new BigDecimal("100.00"), total);
    }

    @Test
    void sedanLongTermUsesDiscountedDailyRate() {
        var total = pricingCalculator.calculateTotal(VehicleType.SEDAN, new RentalCriteria(10, 0, 5));
        assertEquals(new BigDecimal("150.00"), total);
    }

    @Test
    void vanIncludesCleaningFee() {
        var total = pricingCalculator.calculateTotal(VehicleType.VAN, new RentalCriteria(5, 0, 5));
        assertEquals(new BigDecimal("121.00"), total);
    }

    @Test
    void suvIncludesMileageFee() {
        var total = pricingCalculator.calculateTotal(VehicleType.SUV, new RentalCriteria(5, 100, 5));
        assertEquals(new BigDecimal("325.00"), total);
    }

    @Test
    void pickupTruckAppliesSurchargeForInexperiencedDrivers() {
        var total = pricingCalculator.calculateTotal(VehicleType.PICKUP_TRUCK, new RentalCriteria(5, 0, 2));
        assertEquals(new BigDecimal("165.00"), total);
    }

    @Test
    void pickupTruckDoesNotApplySurchargeForExperiencedDrivers() {
        var total = pricingCalculator.calculateTotal(VehicleType.PICKUP_TRUCK, new RentalCriteria(5, 0, 3));
        assertEquals(new BigDecimal("150.00"), total);
    }

    @Test
    void getOptionsReturnsAllVehicleTypesSortedByPrice() {
        var options = pricingCalculator.getOptions(new RentalCriteria(5, 50, 5));

        assertEquals(4, options.size());
        assertEquals(VehicleType.SEDAN, options.get(0).vehicleType());
        assertEquals(VehicleType.VAN, options.get(1).vehicleType());
        assertEquals(VehicleType.PICKUP_TRUCK, options.get(2).vehicleType());
        assertEquals(VehicleType.SUV, options.get(3).vehicleType());
    }
}
