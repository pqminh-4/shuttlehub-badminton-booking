package com.hutech.badminton.model.enums;

public enum PaymentStatus {
    UNPAID("Chưa thanh toán", "badge-pay-unpaid"),
    PAID("Đã thanh toán", "badge-pay-paid"),
    REFUNDED("Đã hoàn tiền", "badge-pay-refunded");

    private final String displayName;
    private final String badgeClass;

    PaymentStatus(String displayName, String badgeClass) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
