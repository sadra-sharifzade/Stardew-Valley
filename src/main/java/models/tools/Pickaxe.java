package models.tools;

import models.*;
import java.util.HashMap;

public class Pickaxe extends Tool {
    @Override
    public Result use(int direction) {
        User user = App.getCurrentUser();
        Tile tile = Game.getTile(direction);
        Ground ground = tile.getGround();

        // Energy check
        if (user.getEnergy() < getEnergy(user)) {
            return new Result(false, "You don't have enough energy!");
        }

        // Building check
        if (tile.getBuilding() != null) {
            return new Result(false, "You can't remove buildings with a pickaxe!");
        }

        // Remove plowed ground marks
        if (ground.getRepresentation().equals("plowed ground")) {
            ground.setRepresentation("simple ground");
            user.increaseEnergy(-getEnergy(user));
            return new Result(true, "Removed plowed ground marks.");
        }

        GameObject object = tile.getGameObject();
        if (object != null) {
            String rep = object.getRepresentation();

            // Stone can be broken by any pickaxe
            if (rep.equals("stone")) {
                tile.setGameObject(null);
                user.increaseEnergy(-getEnergy(user));
                user.getInventory().addToInventory(object);
                return new Result(true, "Broke the stone.");
            }

            // Handle all mineral types
            switch (rep) {
                // Basic minerals
                case "coal":
                case "quartz":
                case "earth crystal":
                case "frozen tear":
                    return handleMineralMining(user, tile, object, rep);

                // Copper-level minerals
                case "copper rock":
                    return handleMineralMining(user, tile, object, rep, ToolLevel.BASIC);

                // Iron-level minerals
                case "iron rock":
                    return handleMineralMining(user, tile, object, rep, ToolLevel.COPPER);

                // Gold-level minerals
                case "fire quartz":
                case "emerald":
                case "aquamarine":
                case "ruby":
                case "amethyst":
                case "topaz":
                case "jade":
                case "gold rock":
                case "prismatic shard":
                case "diamond":
                    return handleMineralMining(user, tile, object, rep, ToolLevel.IRON);

                // Iridium-level minerals
                case "iridium rock":
                    return handleMineralMining(user, tile, object, rep, ToolLevel.GOLD);

                default:
                    // For other objects
                    tile.setGameObject(null);
                    user.increaseEnergy(-getFailedEnergy(user));
                    return new Result(true, "Removed object from the ground.");
            }
        }

        // If nothing to break
        user.increaseEnergy(-getFailedEnergy(user));
        return new Result(false, "Nothing to break here!");
    }

    private Result handleMineralMining(User user, Tile tile, GameObject mineral, String itemName) {
        tile.setGameObject(null);
        user.getInventory().addToInventory(mineral);
        user.increaseEnergy(-getEnergy(user));
        return new Result(true, "Mined " + itemName + " and added to inventory.");
    }

    private Result handleMineralMining(User user, Tile tile, GameObject mineral, String itemName, ToolLevel requiredLevel) {
        if (this.toolLevel.getLevel() >= requiredLevel.getLevel()) {
            tile.setGameObject(null);
            user.getInventory().addToInventory(mineral);
            user.increaseEnergy(-getEnergy(user));
            return new Result(true, "Mined " + itemName + " and added to inventory.");
        }
        user.increaseEnergy(-getFailedEnergy(user));
        return new Result(false, "Your pickaxe isn't strong enough to mine this " + itemName + "!");
    }

    @Override
    public Result upgrade() {
        // TODO: Implement upgrade logic
        return null;
    }

    @Override
    public int getEnergy(User user) {
        int energyCost = 5 - toolLevel.getLevel(); // Basic:5, Copper:4, Iron:3, Gold:2, Iridium:1

        // Apply mining skill reduction
        if (user.getTavanaiiMine() == 4) {
            energyCost = Math.max(energyCost - 1, 0);
        }

        return Math.max(energyCost, 0);
    }

    public int getFailedEnergy(User user) {
        return Math.max(getEnergy(user) - 1, 0);
    }
}