package models.naturalResources;

import models.GameObject;
import models.Updatable;

public class Crop extends GameObject implements Updatable {
    CropData cropData;
    private boolean isWatered;

    public Crop(int shopPrice, int sellPrice, int energy, String representation, String name, CropData cropData) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.cropData = cropData;
    }

    public boolean isWatered() {
        return isWatered;
    }

    public void setWatered(boolean watered) {
        isWatered = watered;
    }

    public CropData getCropData() {return cropData;}

    @Override
    public void update() {

    }
}
