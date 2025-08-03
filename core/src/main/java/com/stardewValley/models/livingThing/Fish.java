package com.stardewValley.models.livingThing;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.enums.Season;

public class Fish extends GameObject {
    private Season season;
    private Quality quality = Quality.NORMAL;
    private boolean isLegendary = false;

    public enum Quality {
        NORMAL, SILVER, GOLD, IRIDIUM
    }

    public Fish(int shopPrice, int sellPrice, int energy, String representation, String name, Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }

    public Season getSeason() { return season; }

    public void setSeason(Season season) { this.season = season; }

    public Quality getQuality() { return quality; }

    public void setQuality(Quality quality) { this.quality = quality; }

    public void upgradeQuality() {
        switch (quality) {
            case NORMAL -> quality = Quality.SILVER;
            case SILVER -> quality = Quality.GOLD;
            case GOLD -> quality = Quality.IRIDIUM;
            case IRIDIUM -> {} // Max already
        }
    }

    public boolean isLegendary() { return isLegendary; }

    public void setLegendary(boolean legendary) { isLegendary = legendary; }
}
