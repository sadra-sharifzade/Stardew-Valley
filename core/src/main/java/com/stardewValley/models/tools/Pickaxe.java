package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;

import java.util.List;

public class Pickaxe extends Tool {
    public Pickaxe() {
        super(0, 0, 0, "pickaxe", "pickaxe");
    }

    @Override
    public Result use(int direction) {

        Player player = ClientGameController.player;
        Tile tile = player.getTile(direction);
        Ground ground = tile.getGround();

        // Energy check
        if (player.getEnergy() < getEnergy(player)) {
            return new Result(false, "You don't have enough energy!");
        }

        // Remove plowed ground marks
        if (ground == Ground.PLOWED_SOIL) {
            if (!player.increaseEnergy(-getEnergy(player)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGround(Ground.SOIL);
            GameClient.send("tileGroundChanged", List.of("soil",tile.getX(),tile.getY()));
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
                    return handleMineralMining(player, tile, objectName);

                // Copper-level minerals
                case "copper ore":
                    return handleMineralMining(player, tile, objectName, ToolLevel.BASIC);

                // Iron-level minerals
                case "iron ore":
                    return handleMineralMining(player, tile, objectName, ToolLevel.COPPER);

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
                    return handleMineralMining(player, tile, objectName, ToolLevel.IRON);

                // Iridium-level minerals
                case "iridium ore":
                    return handleMineralMining(player, tile, objectName, ToolLevel.GOLD);

                default:
                    // For other objects
                    if (!player.increaseEnergy(-getEnergy(player)))
                        return new Result(false, "you don't have enough energy! use next turn");
                    boolean isSuccessful = player.getInventory().addToInventory(objectName, 1);

                    if (!isSuccessful) {
                        return new Result(false, "the inventory is full!");
                    }
                    tile.setGameObject(ObjectsRegistry.create("empty"));
                    GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(),tile.getGameObject()));
                    GameClient.send("updateInventory", List.of(objectName, 1));
                    player.increaseMiningExperience(10);
                    return new Result(true, "Removed " + objectName + " from the ground. and added to the inventory!");
            }
        }

        // If nothing to break
        if (!player.increaseEnergy(-getFailedEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "Nothing to break here!");
    }

    @Override
    public int getEnergy(Player player) {
        int energyCost = 5 - toolLevel.getLevel(); // Basic:5, Copper:4, Iron:3, Gold:2, Iridium:1

        // Apply mining skill reduction
        if (player.getMineLevel() == 4) {
            energyCost = Math.max(energyCost - 1, 0);
        }

        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * Math.max(energyCost, 0));
    }

    private Result handleMineralMining(Player player, Tile tile, String itemName) {
        if (!player.increaseEnergy(-getEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");
        tile.setGameObject(ObjectsRegistry.create("empty"));
        GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(),tile.getGameObject()));
        int randomAmount = (int) (Math.random() * 4) + 1;
        boolean isSuccessful = player.getInventory().addToInventory(itemName, randomAmount);

        if (!isSuccessful) {
            return new Result(false, "the inventory is full!");
        }

        GameClient.send("updateInventory", List.of(itemName, randomAmount));

        String add = "";
        if (player.getMineLevel() > 1) {
            GameObject object = ObjectsRegistry.getRandomForagingMineral();
            player.getInventory().addToInventory(object, 6 - randomAmount);
            GameClient.send("updateInventory", List.of(object.getName(), 6-randomAmount));

            add = " you also got " + object.getName() + " becuase your mine level is greater than 2";
        }

        player.increaseMiningExperience(10);
        return new Result(true, "Mined " + randomAmount + " of " + itemName + " and added to inventory." + add);
    }

    private Result handleMineralMining(Player player, Tile tile, String itemName, ToolLevel requiredLevel) {
        if (this.toolLevel.getLevel() >= requiredLevel.getLevel()) {
            if (!player.increaseEnergy(-getEnergy(player)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(),tile.getGameObject()));
            int randomAmount = (int) (Math.random() * 4) + 1;
            boolean isSuccessful = player.getInventory().addToInventory(itemName, randomAmount);

            if (!isSuccessful) {
                return new Result(false, "the inventory is full!");
            }

            GameClient.send("updateInventory", List.of(itemName, randomAmount));

            String add = "";
            if (player.getMineLevel() > 1) {
                GameObject object = ObjectsRegistry.getRandomForagingMineral();
                player.getInventory().addToInventory(object, 6 - randomAmount);
                GameClient.send("updateInventory", List.of(object.getName(), 6-randomAmount));

                add = " you also got " + object.getName() + " becuase your mine level is greater than 2";
            }
            player.increaseMiningExperience(10);
            return new Result(true, "Mined " + randomAmount + " of " + itemName + " and added to inventory." + add);
        }
        if (!player.increaseEnergy(-getFailedEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "Your pickaxe isn't strong enough to mine this " + itemName + "!");
    }

    public int getFailedEnergy(Player player) {
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() *
                Math.max(getEnergy(player) - 1, 0));
    }
}
