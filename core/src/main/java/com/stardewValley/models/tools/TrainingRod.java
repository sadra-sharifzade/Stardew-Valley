package com.stardewValley.models.tools;

import com.stardewValley.models.Player;

public class TrainingRod extends FishingPole {
    public TrainingRod() {
        super(25, 12, 0, "training rod", "training rod");
        poleCoefficient = 0.1;
    }


    @Override
    public int getEnergy(Player player) {
        if (player.getFishingExperience() == 4) {
            return 7;
        }
        return 8;
    }
}
