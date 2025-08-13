package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Tree;

import java.util.Arrays;
import java.util.List;

public class Axe extends Tool {
    public Axe() {
        super(0, 0, 0, "axe", "axe");
    }

    @Override
    public Result use(int direction) {
        Player player = ClientGameController.player;
        Tile tile = player.getTile(direction);

        if (player.getEnergy() < getEnergy(player)) {
            return new Result(false, "You don't have enough energy!");
        }

        GameObject object = tile.getGameObject();

        if (object instanceof Tree) {
            //give wood and one random foraging seed
            if (!player.increaseEnergy(-getEnergy(player)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));

            int woodAmount = (int) (Math.random() * 4) + 1; // 1–4 wood
            String seed = getRandomForagingSeed();

            boolean woodAdded = player.getInventory().addToInventory("wood", woodAmount);
            boolean seedAdded = player.getInventory().addToInventory(seed, 1);

            if (!woodAdded || !seedAdded) {
                return new Result(false, "Inventory is full!");
            }
            GameClient.send("updateInventory", List.of("wood", woodAmount));
            GameClient.send("updateInventory", List.of(seed, woodAmount));
            GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(),tile.getGameObject()));
            player.increaseForagingExperience(10);
            return new Result(true, "Chopped the tree and got " + woodAmount + " wood and 1 " + seed + ".");
        }

        if (object.getName().equals("wood")) {
            if (!player.increaseEnergy(-getEnergy(player)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(),tile.getGameObject()));
            boolean woodAdded = player.getInventory().addToInventory("wood", 1);
            if (!woodAdded) {
                return new Result(false, "Inventory is full!");
            }
            GameClient.send("updateInventory", List.of("wood", 1));

            tile.setGameObject(ObjectsRegistry.create("empty"));
            player.increaseForagingExperience(10);
            return new Result(true, "Chopped the wood and got 1 wood.");
        }

        // Tile is empty
        if (!player.increaseEnergy(-getFailedEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "There's nothing to chop here!");
    }

    @Override
    public int getEnergy(Player player) {
        int energyCost = 5 - toolLevel.getLevel();
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * Math.max(energyCost, 0));
    }

    private String getRandomForagingSeed() {
        List<String> FORAGING_SEEDS = Arrays.asList(
                "Acorns", "Maple Seeds", "Pine Cones", "Mahogany Seeds", "Mushroom Tree Seeds"
        );

        int index = (int) (Math.random() * FORAGING_SEEDS.size());
        return FORAGING_SEEDS.get(index);
    }

    public int getFailedEnergy(Player player) {
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() *
                Math.max(getEnergy(player) - 1, 0));
    }
}
