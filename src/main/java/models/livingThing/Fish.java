package models.livingThing;

import models.GameObject;
import models.enums.Season;

public class Fish extends GameObject {
    private Season season;

    public Fish(int shopPrice, int sellPrice, int energy, String representation, String name,Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }
}
