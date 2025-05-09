package models.tools;

import models.GameObject;
import models.Result;
import models.User;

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
    public abstract int getEnergy(User user);

    public Result upgrade(User user) {
        if (toolLevel == ToolLevel.IRIDIUM) {
            return new Result(false, "This tool is already at max level!");
        }

        int cost = getUpgradeCost();
        String oreName = getRequiredOre();

        if (user.getMoney() < cost || !user.getInventory().hasItem(oreName, 5)) {
            return new Result(false, "You don't have enough money or materials to upgrade this tool!");
        }

        user.setMoney(user.getMoney() - cost);
        user.getInventory().removeItemFromInventory(oreName, 5);

        toolLevel = toolLevel.next();
        user.setUpgradedToolToday(true);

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

    protected String getRequiredOre() {
        return switch (toolLevel) {
            case BASIC -> "Copper Bar";
            case COPPER -> "Iron Bar";
            case IRON -> "Gold Bar";
            case GOLD -> "Iridium Bar";
            default -> "";
        };
    }
}
