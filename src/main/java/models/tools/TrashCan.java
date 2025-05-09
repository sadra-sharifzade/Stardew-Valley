package models.tools;

import models.Result;
import models.User;

public class TrashCan extends Tool {
    private double refundRate;

    public TrashCan() {
        super(0, 0, 0, "TC", "trash can");
        this.refundRate = 0.0;
    }

    @Override
    public Result use(int direction) {
        return new Result(false, "TrashCan can't be used directly.");
    }

    @Override
    public int getEnergy(User user) {
        return 0;
    }

    @Override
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
        user.getInventory().removeItemFromInventory(oreName, 5);
        toolLevel = toolLevel.next();
        updateRefundRate();
        user.setUpgradedToolToday(true);

        return new Result(true, "Trash Can upgraded to " + toolLevel + ". Refund rate is now " + (int)(refundRate * 100) + "%.");
    }

    private void updateRefundRate() {
        switch (toolLevel) {
            case COPPER: refundRate = 0.15; break;
            case IRON: refundRate = 0.30; break;
            case GOLD: refundRate = 0.45; break;
            case IRIDIUM: refundRate = 0.60; break;
            default: refundRate = 0.0;
        }
    }

    @Override
    protected int getUpgradeCost() {
        switch (toolLevel) {
            case BASIC: return 1000;
            case COPPER: return 2500;
            case IRON: return 5000;
            case GOLD: return 12500;
            default: return Integer.MAX_VALUE;
        }
    }

    @Override
    protected String getRequiredOre() {
        switch (toolLevel) {
            case BASIC: return "Copper Bar";
            case COPPER: return "Iron Bar";
            case IRON: return "Gold Bar";
            case GOLD: return "Iridium Bar";
            default: return "";
        }
    }

    public double getRefundRate() {
        return refundRate;
    }
}
