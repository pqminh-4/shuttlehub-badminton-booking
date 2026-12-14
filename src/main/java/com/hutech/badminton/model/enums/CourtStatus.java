package com.hutech.badminton.model.enums;

public enum CourtStatus {
    ACTIVE("Đang hoạt động", "bg-success-subtle text-success"),
    MAINTENANCE("Đang bảo trì", "bg-secondary-subtle text-secondary");

    private final String displayName;
    private final String badgeClass;

    CourtStatus(String displayName, String badgeClass) {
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
