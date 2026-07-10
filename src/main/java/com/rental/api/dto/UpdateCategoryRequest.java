package com.rental.api.dto;

public record UpdateCategoryRequest(String name, String description, boolean active) {
}
