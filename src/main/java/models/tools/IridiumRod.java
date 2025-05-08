package models.tools;

import models.Result;
import models.User;

public class IridiumRod extends Tool{
    public IridiumRod() {
        super(7500,3750,0,"I","iridium Rod");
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
