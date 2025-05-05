package models.tools;

import models.GameObject;
import models.Result;
import models.User;

public abstract class Tool extends GameObject {
    ToolLevel toolLevel;
    abstract Result use(int direction);
    abstract Result upgrade();
    abstract int getEnergy(User user);
}
