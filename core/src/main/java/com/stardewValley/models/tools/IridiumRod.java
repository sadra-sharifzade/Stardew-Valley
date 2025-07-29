package com.stardewValley.models.tools;

import com.stardewValley.models.Player;

public class IridiumRod extends FishingPole {
    public IridiumRod() {
        super(7500, 3750, 0, "iridium rod", "iridium Rod");
        poleCoefficient = 1.2;
    }

    @Override
    public int getEnergy(Player player) {
        if (player.getFishingExperience() == 4) {
            return 3;
        }
        return 4;
    }
}
