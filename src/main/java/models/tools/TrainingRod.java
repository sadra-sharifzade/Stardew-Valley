package models.tools;

import models.*;
import models.enums.Season;
import models.livingThing.Fish;

public class TrainingRod extends FishingPole{
    public TrainingRod() {
        super(25,12,0,"T","training rod");
        poleCoefficient = 0.1;
    }


    @Override
    public int getEnergy(User user) {
        if (user.getFishingExperience() == 4){
            return 7;
        }
        return 8;
    }
}
