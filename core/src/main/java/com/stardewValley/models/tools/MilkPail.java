package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.livingThing.Animal;

import java.util.List;

public class MilkPail extends Tool {
    public MilkPail() {
        super(1000, 0, 0, "milk pail", "milk pail");
    }

    @Override
    public Result use(int direction) {
        Player player = ClientGameController.player;
        Tile tile = player.getTile(direction);

        if (tile == null) {
            return new Result(false, "out of map!");
        }

        if (player.getEnergy() < getEnergy(player)) {
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        if (!player.increaseEnergy(-getEnergy(player)))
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
        if (!player.getInventory().addToInventory(product, 1)) return new Result(false, "inventory is full!");
        GameClient.send("updateInventory", List.of(product.getName(), 1));

        milkable.removeProduct(product);
        player.increaseFarmExperience(5);
        return new Result(true, "you gained " + product.getName() + " from the " + milkable.getName() + "!");
    }

    @Override
    public int getEnergy(Player player) {
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * 4);
    }
}
