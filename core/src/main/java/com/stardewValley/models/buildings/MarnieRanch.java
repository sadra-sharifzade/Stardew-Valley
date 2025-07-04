package com.stardewValley.models.buildings;

import com.stardewValley.models.livingThing.Animal;

import java.util.ArrayList;

public class MarnieRanch extends Shop {
    private static final int UNLIMITED = Integer.MAX_VALUE;
    private static MarnieRanch marnieRanch;
    ArrayList<Animal> animals = new ArrayList<Animal>();

    private MarnieRanch() {
        super(21, 52, 16, 11, 9, 16, "marnie ranch");
        reset();
    }

    public static MarnieRanch getInstance() {
        if (marnieRanch == null) {
            marnieRanch = new MarnieRanch();
        }
        return marnieRanch;
    }

    @Override
    public void reset() {
        super.reset();
        products.put("hay", UNLIMITED);
        products.put("milk pail", 1);
        products.put("shear", 1);
    }
}
