package com.hutech.badminton.service;

import com.hutech.badminton.dto.BookingQueryParams;
import com.hutech.badminton.dto.SlotPriceQuote;
import com.hutech.badminton.model.Court;
import com.hutech.badminton.model.PricingRule;
import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import com.hutech.badminton.model.enums.DayType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PricingAndValidatorTest {

    @Test
    @DisplayName("PricingService tính chính xác giá sáng sớm, giờ hành chính, giờ vàng và cuối tuần cho Sân Tiêu chuẩn & VIP")
    void pricingServiceCalculatesDynamicRatesAccurately() {
        PricingService pricingService = new PricingService(null);

        Court stdCourt = new Court("S1", "Sân 01", CourtType.STANDARD, "PVC",
                BigDecimal.valueOf(80000), CourtStatus.ACTIVE, 1, "");
        Court vipCourt = new Court("S5", "Sân 05 VIP", CourtType.VIP, "Yonex",
                BigDecimal.valueOf(110000), CourtStatus.ACTIVE, 5, "");

        List<PricingRule> rules = List.of(
                new PricingRule("Giờ sáng sớm", DayType.WEEKDAY, 5, 9, BigDecimal.valueOf(-20000), true, ""),
                new PricingRule("Giờ hành chính", DayType.WEEKDAY, 9, 17, BigDecimal.ZERO, true, ""),
                new PricingRule("Giờ vàng tối", DayType.WEEKDAY, 17, 21, BigDecimal.valueOf(40000), true, ""),
                new PricingRule("Cuối tuần", DayType.WEEKEND, 5, 23, BigDecimal.valueOf(30000), true, "")
        );

        LocalDate wednesday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.WEDNESDAY));
        LocalDate saturday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SATURDAY));

        SlotPriceQuote stdMorning = pricingService.quoteSlot(stdCourt, wednesday, 6, rules);
        SlotPriceQuote stdNormal = pricingService.quoteSlot(stdCourt, wednesday, 14, rules);
        SlotPriceQuote stdPeak = pricingService.quoteSlot(stdCourt, wednesday, 18, rules);
        SlotPriceQuote vipWeekend = pricingService.quoteSlot(vipCourt, saturday, 19, rules);

        assertThat(stdMorning.unitPrice()).isEqualByComparingTo("60000");
        assertThat(stdNormal.unitPrice()).isEqualByComparingTo("80000");
        assertThat(stdPeak.unitPrice()).isEqualByComparingTo("120000");
        assertThat(vipWeekend.unitPrice()).isEqualByComparingTo("140000");
    }

    @Test
    @DisplayName("BookingPageRequestValidator chuẩn hóa an toàn page=-2, size=500, sort=hackedField (không văng 500)")
    void validatorSanitizesInvalidPaginationAndSortParams() {
        BookingPageRequestValidator validator = new BookingPageRequestValidator();

        BookingQueryParams result = validator.validate("-2", "500", "hackedField,asc");

        assertThat(result.normalizedPage()).isEqualTo(0);
        assertThat(result.normalizedSize()).isEqualTo(BookingPageRequestValidator.MAX_PAGE_SIZE);
        assertThat(result.normalizedSort()).isEqualTo("createdAt,desc");
        assertThat(result.warnings()).hasSize(3);
    }
}
