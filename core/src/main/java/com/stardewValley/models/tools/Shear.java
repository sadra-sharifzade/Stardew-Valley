package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.livingThing.Animal;

import java.util.List;

public class Shear extends Tool {
    public Shear() {
        super(1000, 0, 0, "shear", "Shear");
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
        if (!tile.getGameObject().getName().equalsIgnoreCase("sheep"))
            return new Result(false, "there is no sheep in th given direction!");
        Animal sheep = (Animal) tile.getGameObject();
        GameObject wool = sheep.getProduct("wool");
        if (wool == null) return new Result(false, "the sheep has no wool");
        if (!player.getInventory().addToInventory(wool, 1)) return new Result(false, "inventory is full!");

        GameClient.send("updateInventory", List.of(wool.getName(), 1));

        sheep.removeProduct(wool);
        player.increaseFarmExperience(5);
        return new Result(true, "you gained wool from the sheep!");
    }

    @Override
    public int getEnergy(Player player) {
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * 4);
    }
}
