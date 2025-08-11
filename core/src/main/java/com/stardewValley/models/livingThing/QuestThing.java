package com.stardewValley.models.livingThing;

public class QuestThing {
    private final String item;
    private final int quantity;

    public QuestThing(String item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public String getItem() { return item; }
    public int getQuantity() { return quantity; }

    @Override
    public String toString() {
        return item + ":  x"  + quantity;
    }
}
