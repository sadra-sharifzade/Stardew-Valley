package com.stardewValley.models.buildings;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.stardewValley.client.GameAssetManager;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class Barn extends AnimalHolder {
    public Barn(int x, int y, int width, int height, String name) {
        super(x, y, width, height, name);
        capacity = switch (name) {
            case "barn" -> 4;
            case "big barn" -> 8;
            case "deluxe barn" -> 12;
            default -> throw new IllegalArgumentException("Invalid barn name");
        };
        remainingCapacity = capacity;
    }
    @Override
    public Sprite getSprite() {
        if (sprite == null) {
            sprite = new Sprite(GameAssetManager.getInstance().getBuildingTexture("barn"));
            sprite.setPosition(x* TILE_SIZE, y* TILE_SIZE);
            sprite.setSize(width*TILE_SIZE, height*TILE_SIZE);
        }
        return sprite;
    }


}
