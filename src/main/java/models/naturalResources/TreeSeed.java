package models.naturalResources;

import models.GameObject;
import models.enums.Season;

public class TreeSeed extends GameObject implements Seed {
    String plantName;
    public TreeSeed(int shopPrice, int sellPrice, int energy, String representation, String name, String plantName) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.plantName = plantName;
    }

    @Override
    public String getPlantName() {
        return plantName;
    }
}
