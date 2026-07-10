package com.rental.api.dto;

public record UpdatePricingRuleRequest(String parameters, int priority, boolean active) {
}
