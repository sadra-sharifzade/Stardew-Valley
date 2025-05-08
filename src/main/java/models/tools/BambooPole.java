package models.tools;

import models.Result;
import models.User;

public class BambooPole extends Tool {
    public BambooPole() {
        super(500,250,0,"B","bambooPole");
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
