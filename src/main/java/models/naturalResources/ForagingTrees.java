package models.naturalResources;

import models.GameObject;
import models.enums.Season;


public class ForagingTrees extends GameObject {
    private final Season season = Season.SPECIAL;

    public ForagingTrees(int shopPrice, int sellPrice, int energy, String representation, String name) {
        super(shopPrice, sellPrice, energy, representation, name);
    }

    public Season getSeason() {return season;}
}
