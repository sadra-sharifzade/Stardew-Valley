package com.stardewValley.models.naturalResources;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.enums.Season;


public class ForagingTrees extends GameObject implements Seed {
    private final Season season = Season.SPECIAL;
    String plantName;

    public ForagingTrees(int shopPrice, int sellPrice, int energy, String representation, String name,
                         String plantName) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.plantName = plantName;
    }

    public Season getSeason() {return season;}

    public String getPlantName() {return plantName;}
}
