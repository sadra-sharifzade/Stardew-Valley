package com.stardewValley.models.tools;

import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;

public class Hoe extends Tool {
    public Hoe() {
        super(0, 0, 0, "H", "hoe");
    }

    @Override
    public Result use(int direction) {

        if (direction < 1 || direction > 9 || direction == 5) {
            return new Result(false, "invalid direction!");
        }

        Game game = ClientGameController.game;
        Player player = game.getCurrentPlayer();
        Tile tile = player.getTile(direction);
        Ground ground = tile.getGround();

        if (tile == null) {
            return new Result(false, "out of map!");
        }

        if (player.getEnergy() < getEnergy(player)) {
            return new Result(false, "you don't have enough energy !");
        }

        //energy decrease anyway
        if (!player.increaseEnergy(-getEnergy(player)))
            return new Result(false, "you don't have enough energy! use next turn");

        //should be simple ground and outside of buildings
        if (!tile.getGameObject().getName().equals("empty") || !ground.equals(Ground.SOIL)) {
            return new Result(false, "it works on simple ground only!");
        }


        tile.setGround(Ground.PLOWED_SOIL);
        return new Result(true, "simple ground changed to plowed ground.");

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

}
