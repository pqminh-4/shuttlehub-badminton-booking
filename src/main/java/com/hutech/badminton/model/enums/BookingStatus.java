package com.hutech.badminton.model.enums;

public enum BookingStatus {
    PENDING("Chờ xác nhận", "badge-status-pending"),
    CONFIRMED("Đã xác nhận", "badge-status-confirmed"),
    CHECKED_IN("Đang chơi", "badge-status-checkedin"),
    COMPLETED("Hoàn tất", "badge-status-completed"),
    CANCELLED("Đã hủy", "badge-status-cancelled");

    private final String displayName;
    private final String badgeClass;

    BookingStatus(String displayName, String badgeClass) {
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
