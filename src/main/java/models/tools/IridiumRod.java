package models.tools;

import models.User;

public class IridiumRod extends FishingPole {
    public IridiumRod() {
        super(7500, 3750, 0, "I", "iridium Rod");
        poleCoefficient = 1.2;
    }

    @Override
    public int getEnergy(User user) {
        if (user.getFishingExperience() == 4) {
            return 3;
        }
        return 4;
    }
}
