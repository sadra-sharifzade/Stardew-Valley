package com.stardewValley.models.tools;

import com.stardewValley.client.GameClient;
import com.stardewValley.models.Player;
import com.stardewValley.models.Result;

import java.util.List;

public class TrashCan {
    private ToolLevel toolLevel;
    private double refundRate;

    public TrashCan() {
        this.toolLevel = ToolLevel.BASIC;
        this.refundRate = 0.0;
    }

    public Result upgrade(Player player) {
        if (toolLevel == ToolLevel.IRIDIUM) {
            return new Result(false, "Trash Can is already at max level!");
        }

        int cost = getUpgradeCost();
        String oreName = getRequiredOre();

        if (player.getMoney() < cost || !player.getInventory().hasItem(oreName, 5)) {
            return new Result(false, "You don't have enough money or materials to upgrade the Trash Can!");
        }

        player.setMoney(player.getMoney() - cost);
        player.getInventory().removeFromInventory(oreName, 5);

        GameClient.send("updateInventory", List.of(oreName, -5));

        toolLevel = toolLevel.next();
        updateRefundRate();
        player.setUpgradedToolToday(true);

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
