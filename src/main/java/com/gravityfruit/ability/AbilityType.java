package com.gravityfruit.ability;

public enum AbilityType {
    M1("M1", "Gravity Combat"),
    Z("Z", "Gravity Pull"),
    X("X", "Gravity Push"),
    C("C", "Meteor"),
    V("V", "Gravity Field"),
    F("F", "Black Hole");

    private final String keyLabel;
    private final String displayName;

    AbilityType(String keyLabel, String displayName) {
        this.keyLabel = keyLabel;
        this.displayName = displayName;
    }

    public String getKeyLabel() { return keyLabel; }
    public String getDisplayName() { return displayName; }
}
