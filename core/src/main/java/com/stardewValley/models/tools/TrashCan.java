package models.tools;

import models.Result;
import models.User;

public class TrashCan {
    private ToolLevel toolLevel;
    private double refundRate;

    public TrashCan() {
        this.toolLevel = ToolLevel.BASIC;
        this.refundRate = 0.0;
    }

    public Result upgrade(User user) {
        if (toolLevel == ToolLevel.IRIDIUM) {
            return new Result(false, "Trash Can is already at max level!");
        }

        int cost = getUpgradeCost();
        String oreName = getRequiredOre();

        if (user.getMoney() < cost || !user.getInventory().hasItem(oreName, 5)) {
            return new Result(false, "You don't have enough money or materials to upgrade the Trash Can!");
        }

        user.setMoney(user.getMoney() - cost);
        user.getInventory().removeFromInventory(oreName, 5);
        toolLevel = toolLevel.next();
        updateRefundRate();
        user.setUpgradedToolToday(true);

        return new Result(true,
                          "Trash Can upgraded to " + toolLevel + ". Refund rate is now " + (int) (refundRate * 100) +
                                  "%.");
    }

    private void updateRefundRate() {
        switch (toolLevel) {
            case COPPER:
                refundRate = 0.15;
                break;
            case IRON:
                refundRate = 0.30;
                break;
            case GOLD:
                refundRate = 0.45;
                break;
            case IRIDIUM:
                refundRate = 0.60;
                break;
            default:
                refundRate = 0.0;
        }
    }

    protected int getUpgradeCost() {
        return switch (toolLevel) {
            case BASIC -> 1000;
            case COPPER -> 2500;
            case IRON -> 5000;
            case GOLD -> 12500;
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

    public double getRefundRate() {
        return refundRate;
    }
}
