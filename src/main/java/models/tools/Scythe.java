package models.tools;

import models.*;

public class Scythe extends Tool {
    public Scythe() {
        super(0,0,0,"S","scythe");
    }
    @Override
    public Result use(int direction) {
        if (direction <1 || direction > 9 || direction == 5){
            return new Result(false , "invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);

        if (tile == null) {
            return new Result(false , "out of map!");
        }

        if (user.getEnergy()<getEnergy(user)){
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        user.increaseEnergy(-getEnergy(user));


      return null;
    }

    @Override
    public int getEnergy(User user) {
        return 2;
    }
}
