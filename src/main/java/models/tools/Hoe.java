package models.tools;

import models.*;

public class Hoe extends Tool {
    @Override
    public Result use(int direction) {
        User user = App.getCurrentUser();
        Tile tile = Game.getTile();
        

        return null;
    }

    @Override
    public Result upgrade() {
        return null;
    }

    @Override
    public Result getEnergy() {
        return null;
    }

}
