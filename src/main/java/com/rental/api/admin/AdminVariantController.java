package com.rental.api.admin;

import com.rental.api.dto.CreateVariantRequest;
import com.rental.api.dto.UpdateVariantRequest;
import com.rental.api.dto.VehicleVariantResponse;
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
@RequestMapping("/api/admin")
public class AdminVariantController {

    private final AdminCatalogService adminCatalogService;

    public AdminVariantController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @GetMapping("/categories/{categoryId}/variants")
    public List<VehicleVariantResponse> getVariants(@PathVariable UUID categoryId) {
        return adminCatalogService.getVariants(categoryId).stream()
                .map(VehicleVariantResponse::from)
                .toList();
    }

    @PostMapping("/categories/{categoryId}/variants")
    public VehicleVariantResponse createVariant(
            @PathVariable UUID categoryId,
            @RequestBody CreateVariantRequest request) {
        return VehicleVariantResponse.from(adminCatalogService.createVariant(categoryId, request));
    }

    @PutMapping("/variants/{variantId}")
    public VehicleVariantResponse updateVariant(
            @PathVariable UUID variantId,
            @RequestBody UpdateVariantRequest request) {
        return VehicleVariantResponse.from(adminCatalogService.updateVariant(variantId, request));
    }
}
