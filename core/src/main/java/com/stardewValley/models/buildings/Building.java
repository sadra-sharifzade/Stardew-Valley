package com.stardewValley.models.buildings;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.models.Ground;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class Building extends Area {
    String name;
    transient Sprite sprite;
    public Building(int x, int y, int width, int height, String name) {
        super(x, y, width, height);
        this.defaultGround = Ground.MOSAIC;
        this.name = name;
    }

    public String getName() {return name;}
    public Sprite getSprite() {
        if (sprite == null) {
            sprite = new Sprite(GameAssetManager.getInstance().getBuildingTexture(name));
            sprite.setPosition(x*TILE_SIZE, y*TILE_SIZE);
            sprite.setSize(width*TILE_SIZE, height*TILE_SIZE);
        }
        return sprite;
    }
}
