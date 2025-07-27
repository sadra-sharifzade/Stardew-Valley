package com.stardewValley.models.tools;

import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.ForagingCrops;
import com.stardewValley.models.naturalResources.Tree;

public class Scythe extends Tool {
    public Scythe() {
        super(0, 0, 0, "S", "scythe");
    }

    @Override
    public Result use(int direction) {
        if (direction < 1 || direction > 9 || direction == 5) {
            return new Result(false, "invalid direction!");
        }

        Game game = ClientGameController.game;
        Player player = game.getCurrentPlayer();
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

        GameObject gameObject = tile.getGameObject();

        if (gameObject.getName().equals("empty")) {
            return new Result(false, "nothing here!");
        }

        if (gameObject.getName().equals("grass")) {
            tile.setGameObject(ObjectsRegistry.create("empty"));
            return new Result(true, "you cut the grass.");
        }

        if (gameObject.getName().equals("fiber")) {
            tile.setGameObject(ObjectsRegistry.create("empty"));
            boolean isSuccessful = player.getInventory().addToInventory("fiber", 1);

            if (!isSuccessful) {
                return new Result(false, "the inventory is full!");
            }
            return new Result(true, "you cut the fiber.");
        }
        if (gameObject instanceof Crop crop) {
            if (crop.getCurrentStage() == 0) {
                player.increaseFarmExperience(5);
                if (!crop.getCropData().isOneTime()) {
                    if (crop.getRemainingRegrowthTime() > 0) return new Result(false, "this crop give fruit in " +
                            crop.getRemainingRegrowthTime() + " days");
                    if (!player.getInventory().addToInventory(crop, 1)) return new Result(false, "inventory is full!");
                    crop.setRemainingRegrowthTime(crop.getRegrowthTime());
                    crop.setStages(crop.getCropData().getStages());
                    return new Result(true, "you got " + crop.getName());
                } else {
                    if (!player.getInventory().addToInventory(crop, 1)) return new Result(false, "inventory is full!");
                    tile.setGameObject(ObjectsRegistry.create("empty"));
                    return new Result(true, "you got " + crop.getName());
                }
            } else return new Result(false, "this crop is not fully grown");
        } else if (gameObject instanceof Tree crop) {
            if (crop.getCurrentStage() == 0) {
                player.increaseFarmExperience(5);
                if (crop.getRemainingRegrowthTime() > 0)
                    return new Result(false, "this crop give fruit in " + crop.getRemainingRegrowthTime() + " days");
                if (!player.getInventory().addToInventory(crop.getFruit(), 1))
                    return new Result(false, "inventory is full!");
                crop.setRemainingRegrowthTime(crop.getRegrowthTime());
                return new Result(true, "you got " + crop.getFruit());
            } else return new Result(false, "this crop is not fully grown");
        } else if (gameObject instanceof ForagingCrops crop) {
            player.increaseForagingExperience(10);
            if (!player.getInventory().addToInventory(crop.getName(), 1)) return new Result(false, "inventory is full!");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            return new Result(false, "you got " + crop.getName());
        }
        return new Result(false, "nothing here to use scythe!");
    }

    @Override
    public int getEnergy(Player player) {
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * 2);
    }
}
