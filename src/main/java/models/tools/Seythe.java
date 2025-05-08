package models.tools;

import models.Result;
import models.User;

public class Seythe extends Tool {
    public Seythe() {
        super(0,0,0,"S","seythe");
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
