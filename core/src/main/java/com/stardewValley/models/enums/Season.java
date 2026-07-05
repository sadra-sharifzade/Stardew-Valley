package com.stardewValley.models.enums;

public enum Season {
    SPRING,
    SUMMER,
    FALL,
    WINTER,
    SPECIAL;

    public Season next() {
        Season[] values = Season.values();
        return values[(ordinal() + 1) % (values.length - 1)];
    }
}
