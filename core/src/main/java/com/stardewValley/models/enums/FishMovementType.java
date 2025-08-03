package com.stardewValley.models.enums;

import java.util.Random;

public enum FishMovementType {
    UP, DOWN, STAY, MIXED , SMOOTH , SINKER , FLOATER, DART;

    private static final Random rnd = new Random();

    public static FishMovementType randomBehavior() {
        return values()[rnd.nextInt(values().length)];
    }
}
