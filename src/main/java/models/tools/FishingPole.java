package models.tools;

import models.GameObject;
import models.Result;
import models.User;

public abstract class FishingPole extends GameObject {
    public FishingPole(int shopPrice, int sellPrice, int energy, String representation, String name) {
        super(shopPrice, sellPrice, energy, representation, name);
    }

    public abstract Result use(User user);
    public abstract int getEnergy(User user);
}
