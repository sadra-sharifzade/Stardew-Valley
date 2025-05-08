package models.naturalResources;

import models.GameObject;
import models.enums.Season;

public class ForagingSeed extends GameObject {
    private Season season;

    public ForagingSeed(int shopPrice, int sellPrice, int energy, String representation, String name, Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }

    public Season getSeason() {return season;}
}
