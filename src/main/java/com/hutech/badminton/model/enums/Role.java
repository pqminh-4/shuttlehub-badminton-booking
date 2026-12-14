package com.hutech.badminton.model.enums;

public enum Role {
    CUSTOMER("Khách hàng"),
    ADMIN("Quản trị viên");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
