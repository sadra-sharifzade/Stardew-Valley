package com.stardewValley.models;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public enum Ground {
    SOIL("soil.png"),
    PLOWED_SOIL("plowed_soil.png"),
    MOSAIC("mosaic.png"),
    ROCK("rock.png"),
    WATER("water.png"),
    ;
    private String representation;
    private String color;
    private transient Sprite sprite;

    Ground() {}

    Ground(String path) {
        this.representation = path;
    }

    public void loadSprite() {
        sprite = new Sprite(new Texture(Gdx.files.internal("assets/textures/ground/" + representation)));
        sprite.setSize(TILE_SIZE,TILE_SIZE);
    }

    public Sprite getSprite() {
        if (sprite == null) loadSprite();
        return sprite;
    }

    public String getRepresentation() {return representation;}

    public String getColor() {return color;}
}

