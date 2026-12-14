package com.hutech.badminton.model.enums;

public enum CourtType {
    STANDARD("Sân Tiêu chuẩn", "badge-court-standard"),
    VIP("Sân VIP Thi đấu", "badge-court-vip");

    private final String displayName;
    private final String badgeClass;

    CourtType(String displayName, String badgeClass) {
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
