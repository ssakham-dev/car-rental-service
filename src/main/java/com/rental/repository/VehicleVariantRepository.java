package com.rental.repository;

import com.rental.domain.VehicleVariant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VehicleVariantRepository extends JpaRepository<VehicleVariant, UUID> {

    Optional<VehicleVariant> findByCategoryIdAndCode(UUID categoryId, String code);

    List<VehicleVariant> findByCategoryIdOrderByNameAsc(UUID categoryId);

    boolean existsByCategoryIdAndCode(UUID categoryId, String code);
}
