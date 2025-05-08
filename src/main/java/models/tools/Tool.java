package models.tools;

import models.GameObject;
import models.Result;
import models.User;

public abstract class Tool extends GameObject {
    ToolLevel toolLevel;

    public Tool(int shopPrice, int sellPrice, int energy, String representation, String name) {
        super(shopPrice, sellPrice, energy, representation, name);
        toolLevel = ToolLevel.BASIC;
    }

    abstract Result use(int direction);
    abstract Result upgrade();
    abstract int getEnergy(User user);

}
