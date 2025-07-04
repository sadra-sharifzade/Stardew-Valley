package com.stardewValley.models.naturalResources;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.enums.Season;

public class ForagingCrops extends GameObject {
    private final Season season;

    public ForagingCrops(int shopPrice, int sellPrice, int energy, String representation, String name, Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }

    public Season getSeason() {return season;}
}
