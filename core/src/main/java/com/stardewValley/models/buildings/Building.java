package com.stardewValley.models.buildings;

import com.stardewValley.models.Ground;

public class Building extends Area {
    String name;

    public Building(int x, int y, int width, int height, String name) {
        super(x, y, width, height);
        this.defaultGround = Ground.MOSAIC;
        this.name = name;
    }

    public String getName() {return name;}
}
