package com.stardewValley.models.tools;

import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;
import com.stardewValley.models.Result;

public abstract class Tool extends GameObject {
    protected ToolLevel toolLevel;

    public Tool(int shopPrice, int sellPrice, int energy, String representation, String name) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.toolLevel = ToolLevel.BASIC;
    }

    public ToolLevel getToolLevel() {
        return toolLevel;
    }

    public abstract Result use(int direction);

    public abstract int getEnergy(Player player);

    public Result upgrade(Player player) {
        if (toolLevel == ToolLevel.IRIDIUM) {
            return new Result(false, "This tool is already at max level!");
        }

        int cost = getUpgradeCost();
        String barName = getRequiredBar();

        if (player.getMoney() < cost || !player.getInventory().hasItem(barName, 5)) {
            return new Result(false, "You don't have enough money or materials to upgrade this tool!");
        }

        player.setMoney(player.getMoney() - cost);
        player.getInventory().removeFromInventory(barName, 5);

        toolLevel = toolLevel.next();
        player.setUpgradedToolToday(true);

        return new Result(true, "Tool upgraded to " + toolLevel + " level.");
    }

    protected int getUpgradeCost() {
        return switch (toolLevel) {
            case BASIC -> 2000;
            case COPPER -> 5000;
            case IRON -> 10000;
            case GOLD -> 25000;
            default -> Integer.MAX_VALUE;
        };
    }

    protected String getRequiredBar() {
        return switch (toolLevel) {
            case BASIC -> "copper bar";
            case COPPER -> "iron bar";
            case IRON -> "gold bar";
            case GOLD -> "iridium bar";
            default -> "";
        };
    }
}
