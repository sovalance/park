package com.amusement.park.model;

public enum AttractionType {
    ROLLER_COASTER("Американские горки"),
    WATER_RIDE("Водные аттракционы"),
    KIDS_RIDE("Детские аттракционы"),
    THRILL_RIDE("Экстремальные аттракционы"),
    FAMILY_RIDE("Семейные аттракционы"),
    SHOW("Шоу");

    private final String displayName;

    AttractionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}