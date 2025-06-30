package models.tools;

import models.*;
import models.naturalResources.Crop;
import models.naturalResources.ForagingCrops;
import models.naturalResources.Tree;

public class Scythe extends Tool {
    public Scythe() {
        super(0, 0, 0, "S", "scythe");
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
            boolean isSuccessful = user.getInventory().addToInventory("fiber", 1);

            if (!isSuccessful) {
                return new Result(false, "the inventory is full!");
            }
            return new Result(true, "you cut the fiber.");
        }
        if (gameObject instanceof Crop crop) {
            if (crop.getCurrentStage() == 0) {
                user.increaseFarmExperience(5);
                if (!crop.getCropData().isOneTime()) {
                    if (crop.getRemainingRegrowthTime() > 0) return new Result(false, "this crop give fruit in " +
                            crop.getRemainingRegrowthTime() + " days");
                    if (!user.getInventory().addToInventory(crop, 1)) return new Result(false, "inventory is full!");
                    crop.setRemainingRegrowthTime(crop.getRegrowthTime());
                    crop.setStages(crop.getCropData().getStages());
                    return new Result(true, "you got " + crop.getName());
                } else {
                    if (!user.getInventory().addToInventory(crop, 1)) return new Result(false, "inventory is full!");
                    tile.setGameObject(ObjectsRegistry.create("empty"));
                    return new Result(true, "you got " + crop.getName());
                }
            } else return new Result(false, "this crop is not fully grown");
        } else if (gameObject instanceof Tree crop) {
            if (crop.getCurrentStage() == 0) {
                user.increaseFarmExperience(5);
                if (crop.getRemainingRegrowthTime() > 0)
                    return new Result(false, "this crop give fruit in " + crop.getRemainingRegrowthTime() + " days");
                if (!user.getInventory().addToInventory(crop.getFruit(), 1))
                    return new Result(false, "inventory is full!");
                crop.setRemainingRegrowthTime(crop.getRegrowthTime());
                return new Result(true, "you got " + crop.getFruit());
            } else return new Result(false, "this crop is not fully grown");
        } else if (gameObject instanceof ForagingCrops crop) {
            user.increaseForagingExperience(10);
            if (!user.getInventory().addToInventory(crop.getName(), 1)) return new Result(false, "inventory is full!");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            return new Result(false, "you got " + crop.getName());
        }
        return new Result(false, "nothing here to use scythe!");
    }

    @Override
    public int getEnergy(User user) {
        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() * 2);
    }
}
