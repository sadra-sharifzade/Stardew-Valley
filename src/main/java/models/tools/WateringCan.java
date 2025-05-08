package models.tools;

import models.Result;
import models.User;

public class WateringCan extends Tool {
    public WateringCan() {
        super(0,0,0,"W","watering can");
    }
    @Override
    public Result use(int direction) {
        return null;
    }

    @Override
    public Result upgrade() {
        return null;
    }

    @Override
    public int getEnergy(User user) {
        return 0;
    }
}
