package com.rental.api.admin;

import com.rental.api.dto.CreatePricingRuleRequest;
import com.rental.api.dto.PricingRuleResponse;
import com.rental.api.dto.UpdatePricingRuleRequest;
import com.rental.domain.RuleTargetType;
import com.rental.service.AdminPricingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/pricing-rules")
public class AdminPricingRuleController {

    private final AdminPricingService adminPricingService;

    public AdminPricingRuleController(AdminPricingService adminPricingService) {
        this.adminPricingService = adminPricingService;
    }

    @GetMapping
    public List<PricingRuleResponse> getRules(
            @RequestParam(required = false) RuleTargetType targetType,
            @RequestParam(required = false) UUID targetId) {
        if (targetType != null && targetId != null) {
            return adminPricingService.getRulesForTarget(targetType, targetId).stream()
                    .map(PricingRuleResponse::from)
                    .toList();
        }
        return adminPricingService.getRules().stream()
                .map(PricingRuleResponse::from)
                .toList();
    }

    @PostMapping
    public PricingRuleResponse createRule(@RequestBody CreatePricingRuleRequest request) {
        return PricingRuleResponse.from(adminPricingService.createRule(request));
    }

    @PutMapping("/{ruleId}")
    public PricingRuleResponse updateRule(
            @PathVariable UUID ruleId,
            @RequestBody UpdatePricingRuleRequest request) {
        return PricingRuleResponse.from(adminPricingService.updateRule(ruleId, request));
    }
}
