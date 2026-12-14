package com.hutech.badminton.model.enums;

public enum PaymentMethod {
    CASH("Thanh toán tại sân"),
    VIETQR("Chuyển khoản VietQR");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
