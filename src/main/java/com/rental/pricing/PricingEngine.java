package com.rental.pricing;

import com.rental.domain.RentalCriteria;
import com.rental.domain.VehicleCategory;
import com.rental.domain.VehicleType;
import com.rental.domain.VehicleTypeMapper;
import com.rental.domain.VehicleVariant;
import com.rental.pricing.strategy.PricingStrategy;
import com.rental.repository.VehicleCategoryRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class PricingEngine {

    private final VehicleCategoryRepository vehicleCategoryRepository;
    private final Map<PricingStrategy.PricingStrategyType, PricingStrategy> strategies;

    public PricingEngine(
            VehicleCategoryRepository vehicleCategoryRepository,
            List<PricingStrategy> pricingStrategies) {
        this.vehicleCategoryRepository = vehicleCategoryRepository;
        this.strategies = new EnumMap<>(PricingStrategy.PricingStrategyType.class);
        for (PricingStrategy strategy : pricingStrategies) {
            this.strategies.put(strategy.getStrategyType(), strategy);
        }
    }

    public BigDecimal calculateTotal(
            VehicleCategory category,
            VehicleVariant variant,
            RentalCriteria criteria) {
        return selectStrategy(category).calculateTotal(category, variant, criteria);
    }

    public List<RentalOption> getOptions(RentalCriteria criteria) {
        return vehicleCategoryRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(category -> new RentalOption(
                        VehicleTypeMapper.fromCategoryCode(category.getCode()),
                        calculateTotal(category, null, criteria)))
                .sorted(Comparator.comparing(RentalOption::totalPrice))
                .toList();
    }

    private PricingStrategy selectStrategy(VehicleCategory category) {
        var strategyType = mapStrategyType(category.getPricingStrategyType());
        var strategy = strategies.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException(
                    "No pricing strategy registered for type: " + category.getPricingStrategyType());
        }
        return strategy;
    }

    private PricingStrategy.PricingStrategyType mapStrategyType(
            com.rental.domain.PricingStrategyType pricingStrategyType) {
        return switch (pricingStrategyType) {
            case RULE_BASED -> PricingStrategy.PricingStrategyType.RULE_BASED;
        };
    }

    public record RentalOption(VehicleType vehicleType, BigDecimal totalPrice) {
    }
}
