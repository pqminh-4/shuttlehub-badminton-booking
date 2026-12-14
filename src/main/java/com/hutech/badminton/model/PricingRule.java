package com.hutech.badminton.model;

import com.hutech.badminton.model.enums.DayType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(name = "pricing_rules")
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên khung giá không được để trống")
    @Size(max = 100, message = "Tên khung giá tối đa 100 ký tự")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Loại ngày áp dụng không được để trống")
    @Enumerated(EnumType.STRING)
    @Column(name = "day_type", nullable = false, length = 20)
    private DayType dayType = DayType.WEEKDAY;

    @Min(value = 5, message = "Giờ bắt đầu từ 5h")
    @Max(value = 22, message = "Giờ bắt đầu tối đa 22h")
    @Column(name = "start_hour", nullable = false)
    private int startHour;

    @Min(value = 6, message = "Giờ kết thúc từ 6h")
    @Max(value = 23, message = "Giờ kết thúc tối đa 23h")
    @Column(name = "end_hour", nullable = false)
    private int endHour;

    @NotNull(message = "Mức điều chỉnh giá không được để trống")
    @Column(name = "price_adjustment", nullable = false, precision = 12, scale = 0)
    private BigDecimal priceAdjustment = BigDecimal.ZERO;

    @Column(nullable = false)
    private boolean active = true;

    @Size(max = 255)
    @Column(length = 255)
    private String description;

    public PricingRule() {
    }

    public PricingRule(String name, DayType dayType, int startHour, int endHour,
                       BigDecimal priceAdjustment, boolean active, String description) {
        this.name = name;
        this.dayType = dayType;
        this.startHour = startHour;
        this.endHour = endHour;
        this.priceAdjustment = priceAdjustment;
        this.active = active;
        this.description = description;
    }

    public boolean matches(DayType targetDayType, int hour) {
        return active && this.dayType == targetDayType && hour >= this.startHour && hour < this.endHour;
    }

    public String getTimeRangeLabel() {
        return String.format("%02d:00 – %02d:00", startHour, endHour);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DayType getDayType() {
        return dayType;
    }

    public void setDayType(DayType dayType) {
        this.dayType = dayType;
    }

    public int getStartHour() {
        return startHour;
    }

    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }

    public int getEndHour() {
        return endHour;
    }

    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }

    public BigDecimal getPriceAdjustment() {
        return priceAdjustment;
    }

    public void setPriceAdjustment(BigDecimal priceAdjustment) {
        this.priceAdjustment = priceAdjustment;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
