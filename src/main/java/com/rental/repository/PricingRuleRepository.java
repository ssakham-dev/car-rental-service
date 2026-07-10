package com.rental.repository;

import com.rental.domain.PricingRule;
import com.rental.domain.RuleTargetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PricingRuleRepository extends JpaRepository<PricingRule, UUID> {

    List<PricingRule> findByTargetTypeAndTargetIdAndActiveTrueOrderByPriorityAsc(
            RuleTargetType targetType, UUID targetId);

    List<PricingRule> findByActiveTrueOrderByTargetTypeAscTargetIdAscPriorityAsc();
}
