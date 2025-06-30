package models.tools;

import models.User;

public class FiberglassRod extends FishingPole {
    public FiberglassRod() {
        super(1800, 900, 0, "F", "fiberglass rod");
        poleCoefficient = 0.9;
    }

    @Override
    public int getEnergy(User user) {
        if (user.getFishingExperience() == 4) {
            return 5;
        }
        return 6;
    }
}
