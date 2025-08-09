package com.stardewValley.models;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.stardewValley.client.GameAssetManager;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public enum Ground {
    SOIL,
    PLOWED_SOIL,
    MOSAIC,
    ROCK,
    WATER;
    private transient Sprite sprite;

    Ground() {}


    public void loadSprite() {
        sprite = new Sprite(GameAssetManager.getInstance().getGroundTexture(name(),"fall"));
        sprite.setSize(TILE_SIZE,TILE_SIZE);
    }

    public Sprite getSprite() {
        if (sprite == null) loadSprite();
        return sprite;
    }
    public void changeSeason(String season) {
        sprite.setTexture(GameAssetManager.getInstance().getGroundTexture(name(),season));
    }
}

