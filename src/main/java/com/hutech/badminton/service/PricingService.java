package com.hutech.badminton.service;

import com.hutech.badminton.dto.SlotPriceQuote;
import com.hutech.badminton.exception.BusinessException;
import com.hutech.badminton.exception.ResourceNotFoundException;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.enums.DayType;
import com.hutech.badminton.repository.PricingRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class PricingService {

    private static final BigDecimal MIN_SLOT_PRICE = BigDecimal.valueOf(20000);

    private final PricingRuleRepository pricingRuleRepository;

    public PricingService(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    public DayType resolveDayType(LocalDate date) {
        DayOfWeek dow = date.getDayOfWeek();
        return (dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY)
                ? DayType.WEEKEND
                : DayType.WEEKDAY;
    }

    @Transactional(readOnly = true)
    public List<PricingRule> findAllRules() {
        return pricingRuleRepository.findAllByOrderByDayTypeAscStartHourAsc();
    }

    @Transactional(readOnly = true)
    public List<PricingRule> findActiveRules() {
        return pricingRuleRepository.findByActiveTrueOrderByDayTypeAscStartHourAsc();
    }

    @Transactional(readOnly = true)
    public PricingRule findById(Long id) {
        return pricingRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy quy tắc giá #" + id));
    }

    @Transactional(readOnly = true)
    public SlotPriceQuote quoteSlot(Court court, LocalDate date, int startHour) {
        return quoteSlot(court, date, startHour, findActiveRules());
    }

    public SlotPriceQuote quoteSlot(Court court, LocalDate date, int startHour, List<PricingRule> activeRules) {
        DayType dayType = resolveDayType(date);
        for (PricingRule rule : activeRules) {
            if (rule.matches(dayType, startHour)) {
                BigDecimal computed = court.getBasePrice().add(rule.getPriceAdjustment());
                if (computed.compareTo(MIN_SLOT_PRICE) < 0) {
                    computed = MIN_SLOT_PRICE;
                }
                return new SlotPriceQuote(computed, rule.getName());
            }
        }
        return new SlotPriceQuote(court.getBasePrice(), "Giá cơ bản");
    }

    @Transactional
    public PricingRule saveRule(PricingRule rule) {
        if (rule.getEndHour() <= rule.getStartHour()) {
            throw new BusinessException("Giờ kết thúc phải lớn hơn giờ bắt đầu.");
        }
        if (rule.getStartHour() < 5 || rule.getEndHour() > 23) {
            throw new BusinessException("Khung giờ áp dụng phải nằm trong khoảng 05:00 – 23:00.");
        }
        return pricingRuleRepository.save(rule);
    }

    @Transactional
    public void toggleActive(Long id) {
        PricingRule rule = findById(id);
        rule.setActive(!rule.isActive());
        pricingRuleRepository.save(rule);
    }

    @Transactional
    public void deleteRule(Long id) {
        PricingRule rule = findById(id);
        pricingRuleRepository.delete(rule);
    }
}
