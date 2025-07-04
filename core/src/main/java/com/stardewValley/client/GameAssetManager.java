package com.stardewValley.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class GameAssetManager {
    private static GameAssetManager instance = new GameAssetManager();
    private Skin skin = new Skin(Gdx.files.internal("assets/skin/pixthulhu-ui.json"));
    public static GameAssetManager getInstance() {return instance;}
    public Skin getSkin() {return skin;}
}
