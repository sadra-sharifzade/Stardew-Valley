package models.tools;

import models.App;
import models.ObjectsRegistry;
import models.Result;
import models.User;
import models.enums.Season;
import models.livingThing.Fish;

public class BambooPole extends FishingPole {
    public BambooPole() {
        super(500,250,0,"B","bambooPole");
        poleCoefficient = 0.5;
    }




    @Override
    public int getEnergy(User user) {
        if (user.getFishingExperience() == 4){
            return 7;
        }
        return 8;
    }
}
