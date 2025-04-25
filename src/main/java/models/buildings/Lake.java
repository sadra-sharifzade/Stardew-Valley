package models.buildings;

import models.Ground;

public class Lake extends Area {
    public Lake(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.defaultGround = Ground.WATER;
    }
}
