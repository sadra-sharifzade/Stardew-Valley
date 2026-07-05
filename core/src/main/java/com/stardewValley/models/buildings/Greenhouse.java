package com.stardewValley.models.buildings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;

public class Greenhouse extends Building {
    private boolean isFixed;

    public Greenhouse(int x, int y) {
        super(x, y, 8, 7, "greenhouse");
    }

    public boolean isFixed() {return isFixed;}

    public void setFixed(boolean fixed) {isFixed = fixed;}

    public void build() {
        sprite.setTexture(new Texture(Gdx.files.internal("assets/textures/buildings/greenhouse_built.png")));
    }
}
