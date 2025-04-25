package models.buildings;

import models.Ground;

public class Quarry extends Area {
    public Quarry(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.defaultGround = Ground.ROCK;
    }
}
