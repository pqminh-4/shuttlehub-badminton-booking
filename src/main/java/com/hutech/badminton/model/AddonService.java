package com.hutech.badminton.model;

import com.hutech.badminton.model.enums.ServiceCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Entity
@Table(name = "addon_services")
public class AddonService {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên dịch vụ không được để trống")
    @Size(max = 120, message = "Tên dịch vụ tối đa 120 ký tự")
    @Column(nullable = false, length = 120)
    private String name;

    @NotNull(message = "Danh mục dịch vụ không được để trống")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private ServiceCategory category = ServiceCategory.BEVERAGE;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Size(max = 30)
    @Column(nullable = false, length = 30)
    private String unit;

    @NotNull(message = "Đơn giá không được để trống")
    @DecimalMin(value = "1000", message = "Đơn giá tối thiểu 1.000đ")
    @Column(nullable = false, precision = 12, scale = 0)
    private BigDecimal price;

    @Min(value = 0, message = "Tồn kho không được âm")
    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity = 50;

    @Column(nullable = false)
    private boolean active = true;

    public AddonService() {
    }

    public AddonService(String name, ServiceCategory category, String unit,
                        BigDecimal price, int stockQuantity, boolean active) {
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.active = active;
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

    public ServiceCategory getCategory() {
        return category;
    }

    public void setCategory(ServiceCategory category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
