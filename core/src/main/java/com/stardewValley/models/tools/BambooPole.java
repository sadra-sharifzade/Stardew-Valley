package com.stardewValley.models.tools;

import com.stardewValley.models.Player;

public class BambooPole extends FishingPole {
    public BambooPole() {
        super(500, 250, 0, "bamboo pole", "bambooPole");
        poleCoefficient = 0.5;
    }


    @Override
    public int getEnergy(Player player) {
        if (player.getFishingExperience() == 4) {
            return 7;
        }
        return 8;
    }
}
