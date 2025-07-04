package com.stardewValley.models.tools;

public enum ToolLevel {
    BASIC(0),
    COPPER(1),
    IRON(2),
    GOLD(3),
    IRIDIUM(4);

    private final int level;

    ToolLevel(int level) {
        this.level = level;
    }

    public int getLevel() {
        return level;
    }

    public ToolLevel next() {
        return switch (this) {
            case BASIC -> COPPER;
            case COPPER -> IRON;
            case IRON -> GOLD;
            case GOLD -> IRIDIUM;
            default -> IRIDIUM; // already max level
        };
    }
}
