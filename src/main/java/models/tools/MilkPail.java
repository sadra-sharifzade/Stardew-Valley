package models.tools;

import models.Result;
import models.User;

public class MilkPail extends Tool {
    public MilkPail() {
        super(0,0,0,"M","milk pail");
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
