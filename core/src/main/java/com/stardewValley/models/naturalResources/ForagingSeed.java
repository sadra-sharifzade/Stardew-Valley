package models.naturalResources;

import models.GameObject;
import models.enums.Season;

public class ForagingSeed extends GameObject implements Seed {
    private final Season season;
    private String plantName;

    public ForagingSeed(int shopPrice, int sellPrice, int energy, String representation, String name, Season season) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.season = season;
    }

    public Season getSeason() {return season;}

    public String getPlantName() {return plantName;}

    public void setPlantName(String plantName) {this.plantName = plantName;}
}
