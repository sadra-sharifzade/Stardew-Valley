package models.tools;

import models.Result;
import models.User;

public class TrainingRod extends Tool{
    public TrainingRod() {
        super(25,12,0,"T","training rod");
    }

    @Override
    public Result use(int direction) {
        return null;
    }

    @Override
    public int getEnergy(User user) {
        return 0;
    }
}
