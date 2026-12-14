package com.hutech.badminton.model.enums;

public enum ServiceCategory {
    RACKET("Thuê vợt", "bi-lightning-charge"),
    SHUTTLECOCK("Cầu lông", "bi-bullseye"),
    BEVERAGE("Nước uống", "bi-cup-straw"),
    OTHER("Phụ kiện khác", "bi-bag-plus");

    private final String displayName;
    private final String iconClass;

    ServiceCategory(String displayName, String iconClass) {
        this.displayName = displayName;
        this.iconClass = iconClass;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIconClass() {
        return iconClass;
    }
}
