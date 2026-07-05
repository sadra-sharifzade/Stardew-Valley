package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.Tree;

import java.util.List;

public class WateringCan extends Tool {
    int amountOfUsed;

    public WateringCan() {
        super(0, 0, 0, "watering can", "watering can");
        this.amountOfUsed = 0;
    }

    @Override
    public Result use(int direction) {
        Player player = ClientGameController.player;
        Tile tile = player.getTile(direction);

        if (player.getEnergy() < getEnergy(player)) {
            return new Result(false, "You don't have enough energy!");
        }

        switch (toolLevel) {
            case ToolLevel.BASIC:
                if (amountOfUsed >= 40) return new Result(false, "no water !");
                break;
            case ToolLevel.COPPER:
                if (amountOfUsed >= 55) return new Result(false, "no water !");
                break;
            case ToolLevel.IRON:
                if (amountOfUsed >= 70) return new Result(false, "no water !");
                break;
            case ToolLevel.GOLD:
                if (amountOfUsed >= 85) return new Result(false, "no water !");
                break;
            case ToolLevel.IRIDIUM:
                if (amountOfUsed >= 100) return new Result(false, "no water !");

                break;
            default:
                break;
        }

        GameObject object = tile.getGameObject();
        if (!player.increaseEnergy(-getEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");

        if (object instanceof Tree tree) {
            tree.setWatered(true);
            GameClient.send("watered", List.of(tile.getX(), tile.getY()));
            this.amountOfUsed++;
        } else if (object instanceof Crop crop) {
            crop.setWatered(true);
            GameClient.send("watered", List.of(tile.getX(), tile.getY()));
            this.amountOfUsed++;
        }

        if (tile.getGround() == Ground.WATER) {
            this.amountOfUsed = 0;
            return new Result(true, "watering can got full again!");
        }
        player.setIsWatering(true);

        return new Result(true, "the " + object.getName() + " watered. ");

    }

    @Override
    public int getEnergy(Player player) {
        int energyCost = 0;
        if (toolLevel == ToolLevel.BASIC) {
            energyCost = 5;
        } else if (toolLevel == ToolLevel.COPPER) {
            energyCost = 4;
        } else if (toolLevel == ToolLevel.IRON) {
            energyCost = 3;
        } else if (toolLevel == ToolLevel.GOLD) {
            energyCost = 2;
        } else if (toolLevel == ToolLevel.IRIDIUM) {
            energyCost = 1;
        }

        if (player.getFarmLevel() == 4) {
            energyCost -= 1;
        }
        return (int) (ClientGameController.game.getCurrentWeather().getToolUseCoefficient() * energyCost);
    }

    public int getHowMuchWater() {
        switch (toolLevel) {
            case ToolLevel.BASIC:
                return 40 - amountOfUsed;
            case ToolLevel.COPPER:
                return 55 - amountOfUsed;
            case ToolLevel.IRON:
                return 70 - amountOfUsed;
            case ToolLevel.GOLD:
                return 85 - amountOfUsed;
            case ToolLevel.IRIDIUM:
                return 100 - amountOfUsed;
            default:
                break;
        }
        return 0;
    }
}
