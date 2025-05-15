package models.tools;

import models.*;
import models.livingThing.Animal;

public class MilkPail extends Tool {
    public MilkPail() {
        super(1000, 0, 0, "M", "milk pail");
    }

    @Override
    public Result use(int direction) {
        if (direction < 1 || direction > 9 || direction == 5) {
            return new Result(false, "invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);

        if (tile == null) {
            return new Result(false, "out of map!");
        }

        if (user.getEnergy() < getEnergy(user)) {
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        if (!user.increaseEnergy(-getEnergy(user)))
            return new Result(false, "you don't have enough energy! use next turn");
        if (!tile.getGameObject().getName().equalsIgnoreCase("goat") &&
                !tile.getGameObject().getName().equalsIgnoreCase("cow"))
            return new Result(false, "there is no goat or cow in th given direction!");
        Animal milkable = (Animal) tile.getGameObject();
        GameObject product = null;
        int i = 0;
        if (milkable.getName().equalsIgnoreCase("cow")) {
            if ((product = milkable.getProduct("milk")) != null) {
                i++;
            } else if ((product = milkable.getProduct("large milk")) != null) {
                i--;
            } else return new Result(false, "this cow doesn't have a milk!");
        } else {
            if ((product = milkable.getProduct("goat milk")) != null) {
                i++;
            } else if ((product = milkable.getProduct("large goat milk")) != null) {
                i--;
            } else return new Result(false, "this goat doesn't have a milk!");
        }
        if (!user.getInventory().addToInventory(product, 1)) return new Result(false, "inventory is full!");
        milkable.removeProduct(product);
        user.increaseFarmExperience(5);
        return new Result(true, "you gained " + product.getName() + " from the " + milkable.getName() + "!");
    }

    @Override
    public int getEnergy(User user) {
        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() * 4);
    }
}
