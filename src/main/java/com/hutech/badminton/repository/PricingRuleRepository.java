package com.hutech.badminton.repository;

import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.enums.DayType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {

    List<PricingRule> findAllByOrderByDayTypeAscStartHourAsc();

    List<PricingRule> findByActiveTrueOrderByDayTypeAscStartHourAsc();

    List<PricingRule> findByDayTypeAndActiveTrueOrderByStartHourAsc(DayType dayType);
}
