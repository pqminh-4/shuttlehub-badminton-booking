package com.hutech.badminton.model;

import com.hutech.badminton.model.enums.CourtStatus;
import com.hutech.badminton.model.enums.CourtType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(name = "courts")
public class Court {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Mã sân không được để trống")
    @Size(max = 20, message = "Mã sân tối đa 20 ký tự")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Tên sân không được để trống")
    @Size(max = 100, message = "Tên sân tối đa 100 ký tự")
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull(message = "Loại sân không được để trống")
    @Enumerated(EnumType.STRING)
    @Column(name = "court_type", nullable = false, length = 20)
    private CourtType courtType = CourtType.STANDARD;

    @NotBlank(message = "Loại mặt sân không được để trống")
    @Size(max = 120, message = "Mô tả mặt sân tối đa 120 ký tự")
    @Column(name = "surface_type", nullable = false, length = 120)
    private String surfaceType;

    @NotNull(message = "Giá cơ bản không được để trống")
    @DecimalMin(value = "20000", message = "Giá cơ bản tối thiểu 20.000đ/giờ")
    @Column(name = "base_price", nullable = false, precision = 12, scale = 0)
    private BigDecimal basePrice;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CourtStatus status = CourtStatus.ACTIVE;

    @Min(value = 1, message = "Thứ tự hiển thị tối thiểu là 1")
    @Column(name = "display_order", nullable = false)
    private int displayOrder = 1;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    @Column(length = 500)
    private String description;

    public Court() {
    }

    public Court(String code, String name, CourtType courtType, String surfaceType,
                 BigDecimal basePrice, CourtStatus status, int displayOrder, String description) {
        this.code = code;
        this.name = name;
        this.courtType = courtType;
        this.surfaceType = surfaceType;
        this.basePrice = basePrice;
        this.status = status;
        this.displayOrder = displayOrder;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CourtType getCourtType() {
        return courtType;
    }

    public void setCourtType(CourtType courtType) {
        this.courtType = courtType;
    }

    public String getSurfaceType() {
        return surfaceType;
    }

    public void setSurfaceType(String surfaceType) {
        this.surfaceType = surfaceType;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public CourtStatus getStatus() {
        return status;
    }

    public void setStatus(CourtStatus status) {
        this.status = status;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
