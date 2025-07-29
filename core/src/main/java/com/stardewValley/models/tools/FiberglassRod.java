package com.stardewValley.models.tools;

import com.stardewValley.models.Player;

public class FiberglassRod extends FishingPole {
    public FiberglassRod() {
        super(1800, 900, 0, "fiberglass rod", "fiberglass rod");
        poleCoefficient = 0.9;
    }

    @Override
    public int getEnergy(Player player) {
        if (player.getFishingExperience() == 4) {
            return 5;
        }
        return 6;
    }
}
