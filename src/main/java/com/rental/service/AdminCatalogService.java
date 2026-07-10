package com.rental.service;

import com.rental.api.dto.CreateCategoryRequest;
import com.rental.api.dto.CreateVariantRequest;
import com.rental.api.dto.UpdateCategoryRequest;
import com.rental.api.dto.UpdateVariantRequest;
import com.rental.domain.VehicleCategory;
import com.rental.domain.VehicleVariant;
import com.rental.exception.CategoryNotFoundException;
import com.rental.repository.VehicleCategoryRepository;
import com.rental.repository.VehicleVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AdminCatalogService {

    private final VehicleCategoryRepository vehicleCategoryRepository;
    private final VehicleVariantRepository vehicleVariantRepository;

    public AdminCatalogService(
            VehicleCategoryRepository vehicleCategoryRepository,
            VehicleVariantRepository vehicleVariantRepository) {
        this.vehicleCategoryRepository = vehicleCategoryRepository;
        this.vehicleVariantRepository = vehicleVariantRepository;
    }

    @Transactional(readOnly = true)
    public List<VehicleCategory> getCategories() {
        return vehicleCategoryRepository.findAll();
    }

    public VehicleCategory createCategory(CreateCategoryRequest request) {
        if (vehicleCategoryRepository.existsByCode(request.code())) {
            throw new IllegalArgumentException("Category code already exists: " + request.code());
        }
        var category = new VehicleCategory(request.code(), request.name(), request.description());
        return vehicleCategoryRepository.save(category);
    }

    public VehicleCategory updateCategory(UUID categoryId, UpdateCategoryRequest request) {
        var category = vehicleCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId.toString()));
        category.updateDetails(request.name(), request.description(), request.active());
        return vehicleCategoryRepository.save(category);
    }

    @Transactional(readOnly = true)
    public List<VehicleVariant> getVariants(UUID categoryId) {
        return vehicleVariantRepository.findByCategoryIdOrderByNameAsc(categoryId);
    }

    public VehicleVariant createVariant(UUID categoryId, CreateVariantRequest request) {
        var category = vehicleCategoryRepository.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException(categoryId.toString()));
        if (vehicleVariantRepository.existsByCategoryIdAndCode(categoryId, request.code())) {
            throw new IllegalArgumentException("Variant code already exists: " + request.code());
        }
        var variant = new VehicleVariant(category, request.code(), request.name());
        return vehicleVariantRepository.save(variant);
    }

    public VehicleVariant updateVariant(UUID variantId, UpdateVariantRequest request) {
        var variant = vehicleVariantRepository.findById(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle variant not found: " + variantId));
        variant.updateDetails(request.name(), request.active());
        return vehicleVariantRepository.save(variant);
    }
}
