package com.rental.service;

import com.rental.api.dto.CreatePricingRuleRequest;
import com.rental.api.dto.UpdatePricingRuleRequest;
import com.rental.domain.PricingRule;
import com.rental.domain.RuleTargetType;
import com.rental.repository.PricingRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AdminPricingService {

    private final PricingRuleRepository pricingRuleRepository;

    public AdminPricingService(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    @Transactional(readOnly = true)
    public List<PricingRule> getRules() {
        return pricingRuleRepository.findAll();
    }

    public PricingRule createRule(CreatePricingRuleRequest request) {
        var rule = new PricingRule(
                request.targetType(),
                request.targetId(),
                request.ruleType(),
                request.parameters(),
                request.priority());
        return pricingRuleRepository.save(rule);
    }

    public PricingRule updateRule(UUID ruleId, UpdatePricingRuleRequest request) {
        var rule = pricingRuleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Pricing rule not found: " + ruleId));
        rule.update(request.parameters(), request.priority(), request.active());
        return pricingRuleRepository.save(rule);
    }

    @Transactional(readOnly = true)
    public List<PricingRule> getRulesForTarget(RuleTargetType targetType, UUID targetId) {
        return pricingRuleRepository.findByTargetTypeAndTargetIdAndActiveTrueOrderByPriorityAsc(
                targetType, targetId);
    }
}
