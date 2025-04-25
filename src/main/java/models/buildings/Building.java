package models.buildings;

import models.Ground;
import models.Tile;

import java.util.ArrayList;
import java.util.Map;
import java.util.Map.*;

public class Building extends Area{
    public Building(int x, int y, int width, int height) {
        super(x, y, width, height);
        this.defaultGround = Ground.MOSAIC;
    }
}
