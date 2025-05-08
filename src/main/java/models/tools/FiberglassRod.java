package models.tools;

import models.Result;
import models.User;

public class FiberglassRod extends Tool {
    public FiberglassRod() {
        super(1800,900,0,"F","fiberglass rod");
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
