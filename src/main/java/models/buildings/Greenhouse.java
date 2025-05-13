package models.buildings;

import models.buildings.Building;

public class Greenhouse extends Building {
    private boolean isFixed;

    public Greenhouse(int x, int y) {
        super(x, y, 8, 7,"greenhouse");
    }

    public boolean isFixed() {return isFixed;}

    public void setFixed(boolean fixed) {isFixed = fixed;}
}
