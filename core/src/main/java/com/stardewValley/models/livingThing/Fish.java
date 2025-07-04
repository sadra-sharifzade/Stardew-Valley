package com.stardewValley.models.livingThing;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.enums.Season;

public class Fish extends GameObject {
    private Season season;

    public Fish(int shopPrice, int sellPrice, int energy, String representation, String name, Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }

    public Season getSeason() {return season;}

    public void setSeason(Season season) {this.season = season;}
}
