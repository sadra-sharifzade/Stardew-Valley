package models.tools;

import models.Result;
import models.User;

public class TrainingRod extends Tool{
    public TrainingRod() {
        super(25,12,0,"T","training rod");
    }

    @Override
    Result use(int direction) {
        return null;
    }

    @Override
    Result upgrade() {
        return null;
    }

    @Override
    int getEnergy(User user) {
        return 0;
    }
}
