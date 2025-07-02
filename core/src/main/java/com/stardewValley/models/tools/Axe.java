package models.tools;

import models.*;
import models.naturalResources.Tree;

import java.util.Arrays;
import java.util.List;

public class Axe extends Tool {
    public Axe() {
        super(0, 0, 0, "A", "axe");
    }

    @Override
    public Result use(int direction) {
        if (direction < 1 || direction > 9 || direction == 5) {
            return new Result(false, "Invalid direction!");
        }

        Game game = App.getCurrentGame();
        User user = game.getCurrentPlayer();
        Tile tile = user.getTile(direction);

        if (user.getEnergy() < getEnergy(user)) {
            return new Result(false, "You don't have enough energy!");
        }

        GameObject object = tile.getGameObject();

        if (object instanceof Tree) {
            //give wood and one random foraging seed
            if (!user.increaseEnergy(-getEnergy(user)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));

            int woodAmount = (int) (Math.random() * 4) + 1; // 1–4 wood
            String seed = getRandomForagingSeed();

            boolean woodAdded = user.getInventory().addToInventory("wood", woodAmount);
            boolean seedAdded = user.getInventory().addToInventory(seed, 1);

            if (!woodAdded || !seedAdded) {
                return new Result(false, "Inventory is full!");
            }
            user.increaseForagingExperience(10);
            return new Result(true, "Chopped the tree and got " + woodAmount + " wood and 1 " + seed + ".");
        }

        if (object.getName().equals("wood")) {
            if (!user.increaseEnergy(-getEnergy(user)))
                return new Result(false, "you don't have enough energy! use next turn");
            tile.setGameObject(ObjectsRegistry.create("empty"));
            boolean woodAdded = user.getInventory().addToInventory("wood", 1);
            if (!woodAdded) {
                return new Result(false, "Inventory is full!");
            }
            tile.setGameObject(ObjectsRegistry.create("empty"));
            user.increaseForagingExperience(10);
            return new Result(true, "Chopped the wood and got 1 wood.");
        }

        // Tile is empty
        if (!user.increaseEnergy(-getFailedEnergy(user)))
            return new Result(false, "you don't have enough energy! use next turn");
        return new Result(false, "There's nothing to chop here!");
    }

    @Override
    public int getEnergy(User user) {
        int energyCost = 5 - toolLevel.getLevel();
        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() * Math.max(energyCost, 0));
    }

    private String getRandomForagingSeed() {
        List<String> FORAGING_SEEDS = Arrays.asList(
                "Acorns", "Maple Seeds", "Pine Cones", "Mahogany Seeds", "Mushroom Tree Seeds"
        );

        int index = (int) (Math.random() * FORAGING_SEEDS.size());
        return FORAGING_SEEDS.get(index);
    }

    public int getFailedEnergy(User user) {
        return (int) (App.getCurrentGame().getCurrentWeather().getToolUseCoefficient() *
                Math.max(getEnergy(user) - 1, 0));
    }
}
