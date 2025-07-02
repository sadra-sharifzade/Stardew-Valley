package models.tools;

import models.*;

public class Pickaxe extends Tool {
    public Pickaxe() {
        super(0, 0, 0, "P", "pickaxe");
    }

    @Override
    public Result use(int direction) {

        if (direction < 1 || direction > 9 || direction == 5) {
            return new Result(false, "invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);
        Ground ground = tile.getGround();

        // Energy check
        if (user.getEnergy() < getEnergy(user)) {
            return new Result(false, "You don't have enough energy!");
        }

        // Remove plowed ground marks
        if (ground == Ground.PLOWED_SOIL) {
            if (!user.increaseEnergy(-getEnergy(user)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGround(Ground.SOIL);
            return new Result(true, "Removed plowed ground marks.");
        }

        GameObject object = tile.getGameObject();
        if (!object.getName().equals("empty")) {

            String objectName = object.getName();

            objectName = objectName.replace("rock", "ore");

            switch (objectName) {
                // Basic minerals
                case "stone":
                case "coal":
                case "quartz":
                case "earth crystal":
                case "frozen tear":
                    return handleMineralMining(user, tile, objectName);

                // Copper-level minerals
                case "copper ore":
                    return handleMineralMining(user, tile, objectName, ToolLevel.BASIC);

                // Iron-level minerals
                case "iron ore":
                    return handleMineralMining(user, tile, objectName, ToolLevel.COPPER);

                // Gold-level minerals
                case "fire quartz":
                case "emerald":
                case "aquamarine":
                case "ruby":
                case "amethyst":
                case "topaz":
                case "jade":
                case "gold ore":
                case "prismatic shard":
                case "diamond":
                    return handleMineralMining(user, tile, objectName, ToolLevel.IRON);

                // Iridium-level minerals
                case "iridium ore":
                    return handleMineralMining(user, tile, objectName, ToolLevel.GOLD);

                default:
                    // For other objects
                    if (!user.increaseEnergy(-getEnergy(user)))
                        return new Result(false, "you don't have enough energy! use next turn");
                    boolean isSuccessful = user.getInventory().addToInventory(objectName, 1);

                    if (!isSuccessful) {
                        return new Result(false, "the inventory is full!");
                    }
                    tile.setGameObject(ObjectsRegistry.create("empty"));
                    user.increaseMiningExperience(10);
                    return new Result(true, "Removed " + objectName + " from the ground. and added to the inventory!");
            }
        }

        // If nothing to break
        if (!user.increaseEnergy(-getFailedEnergy(user)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "Nothing to break here!");
    }

    @Override
    public int getEnergy(User user) {
        int energyCost = 5 - toolLevel.getLevel(); // Basic:5, Copper:4, Iron:3, Gold:2, Iridium:1

        // Apply mining skill reduction
        if (user.getMineLevel() == 4) {
            energyCost = Math.max(energyCost - 1, 0);
        }

        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() * Math.max(energyCost, 0));
    }

    private Result handleMineralMining(User user, Tile tile, String itemName) {
        if (!user.increaseEnergy(-getEnergy(user)))
            return new Result(false, "you don't have enough energy! use next turn");
        tile.setGameObject(ObjectsRegistry.create("empty"));
        int randomAmount = (int) (Math.random() * 4) + 1;
        boolean isSuccessful = user.getInventory().addToInventory(itemName, randomAmount);

        if (!isSuccessful) {
            return new Result(false, "the inventory is full!");
        }
        String add = "";
        if (user.getMineLevel() > 1) {
            GameObject object = ObjectsRegistry.getRandomForagingMineral();
            user.getInventory().addToInventory(object, 6 - randomAmount);
            add = " you also got " + object.getName() + " becuase your mine level is greater than 2";
        }

        user.increaseMiningExperience(10);
        return new Result(true, "Mined " + randomAmount + " of " + itemName + " and added to inventory." + add);
    }

    private Result handleMineralMining(User user, Tile tile, String itemName, ToolLevel requiredLevel) {
        if (this.toolLevel.getLevel() >= requiredLevel.getLevel()) {
            if (!user.increaseEnergy(-getEnergy(user)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            int randomAmount = (int) (Math.random() * 4) + 1;
            boolean isSuccessful = user.getInventory().addToInventory(itemName, randomAmount);

            if (!isSuccessful) {
                return new Result(false, "the inventory is full!");
            }
            String add = "";
            if (user.getMineLevel() > 1) {
                GameObject object = ObjectsRegistry.getRandomForagingMineral();
                user.getInventory().addToInventory(object, 6 - randomAmount);
                add = " you also got " + object.getName() + " becuase your mine level is greater than 2";
            }
            user.increaseMiningExperience(10);
            return new Result(true, "Mined " + randomAmount + " of " + itemName + " and added to inventory." + add);
        }
        if (!user.increaseEnergy(-getFailedEnergy(user)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "Your pickaxe isn't strong enough to mine this " + itemName + "!");
    }

    public int getFailedEnergy(User user) {
        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() *
                Math.max(getEnergy(user) - 1, 0));
    }
}