package com.rental.api.admin;

import com.rental.api.dto.CreateCategoryRequest;
import com.rental.api.dto.UpdateCategoryRequest;
import com.rental.api.dto.VehicleCategoryResponse;
import com.rental.service.AdminCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryController {

    private final AdminCatalogService adminCatalogService;

    public AdminCategoryController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @GetMapping
    public List<VehicleCategoryResponse> getCategories() {
        return adminCatalogService.getCategories().stream()
                .map(VehicleCategoryResponse::from)
                .toList();
    }

    @PostMapping
    public VehicleCategoryResponse createCategory(@RequestBody CreateCategoryRequest request) {
        return VehicleCategoryResponse.from(adminCatalogService.createCategory(request));
    }

    @PutMapping("/{categoryId}")
    public VehicleCategoryResponse updateCategory(
            @PathVariable UUID categoryId,
            @RequestBody UpdateCategoryRequest request) {
        return VehicleCategoryResponse.from(adminCatalogService.updateCategory(categoryId, request));
    }
}
