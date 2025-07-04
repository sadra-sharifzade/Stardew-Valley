package com.stardewValley.models.enums;

public enum InventoryType {
    NORMAL(12),
    BIG(24),
    DELUXE(100000000);

    private final int size;

    InventoryType(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }
}
