package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PricingCalculator {

    private final Map<VehicleType, PricingStrategy> strategies;

    public PricingCalculator(List<PricingStrategy> pricingStrategies) {
        this.strategies = new EnumMap<>(VehicleType.class);
        for (PricingStrategy strategy : pricingStrategies) {
            this.strategies.put(strategy.getVehicleType(), strategy);
        }
    }

    public BigDecimal calculateTotal(VehicleType vehicleType, RentalCriteria criteria) {
        PricingStrategy strategy = strategies.get(vehicleType);
        if (strategy == null) {
            throw new IllegalArgumentException("No pricing strategy registered for vehicle type: " + vehicleType);
        }
        return strategy.calculateTotal(criteria);
    }

    public List<RentalOption> getOptions(RentalCriteria criteria) {
        return strategies.values().stream()
                .map(strategy -> new RentalOption(
                        strategy.getVehicleType(),
                        strategy.calculateTotal(criteria)))
                .sorted(Comparator.comparing(RentalOption::totalPrice))
                .toList();
    }

    public record RentalOption(VehicleType vehicleType, BigDecimal totalPrice) {
    }
}
