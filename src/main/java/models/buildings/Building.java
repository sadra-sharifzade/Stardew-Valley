package models.buildings;

import models.Ground;
import models.Tile;

import java.util.ArrayList;
import java.util.Map;
import java.util.Map.*;

public class Building extends Area{
    String name;
    public Building(int x, int y, int width, int height,String name) {
        super(x, y, width, height);
        this.defaultGround = Ground.MOSAIC;
        this.name = name;
    }

    public String getName() {return name;}
}
