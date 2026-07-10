package com.rental.repository;

import com.rental.domain.VehicleCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, UUID> {

    Optional<VehicleCategory> findByCode(String code);

    List<VehicleCategory> findByActiveTrueOrderByNameAsc();

    boolean existsByCode(String code);
}
