package com.stardewValley.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

import java.util.*;

public class GameAssetManager {
    private static GameAssetManager instance = new GameAssetManager();
    private Skin skin = new Skin(Gdx.files.internal("assets/skin/pixthulhu-ui.json"));
    public static GameAssetManager getInstance() {return instance;}
    public Skin getSkin() {return skin;}
    public HashMap<String,Texture> textures = new HashMap<>();
    private Texture playerTexture = new Texture(Gdx.files.internal("assets/textures/player_1.png"));
    private HashMap<String,Animation<TextureRegion>> characterAnimations = new HashMap<>();
    GameAssetManager(){
        textures.put("general",new Texture(Gdx.files.internal("assets/textures/general.png")));
        loadAnimations();
    }

    private void loadAnimations() {
        int dir = 0;
        Texture playerTexture = new Texture(Gdx.files.internal("assets/animations/characterAnimation.png")); // 64x32
        TextureRegion[][] tmp = TextureRegion.split(playerTexture, 16, 32);
        for (String direction: new String[] {"walkDown", "walkRight", "walkUp","walkLeft"}) {
            TextureRegion[] animationFrames = new TextureRegion[4];
            for (int i = 0; i < 4; i++) {
                animationFrames[i] = tmp[dir][i];
            }
            dir++;
            characterAnimations.put(direction,new Animation<>(0.3f, animationFrames));
        }
    }

    public List<Image> getMapImages() {
        List<Image> images = new ArrayList<Image>();
        images.add(new Image(new Texture(Gdx.files.internal("assets/maps/1.png"))));
        images.add(new Image(new Texture(Gdx.files.internal("assets/maps/2.png"))));
        images.add(new Image(new Texture(Gdx.files.internal("assets/maps/3.png"))));
        images.add(new Image(new Texture(Gdx.files.internal("assets/maps/4.png"))));
        return images;
    }
    public void addTexture(String fileName){
        textures.put(fileName,new Texture(Gdx.files.internal("assets/animations/"+fileName+".png")));
    }

    public Texture getTexture(String representation) {
        return textures.get(representation);
    }

    public Texture getPlayerTexture() {
        return playerTexture;
    }

    public Animation<TextureRegion> getCharacterAnimation(String direction) {
        return characterAnimations.get(direction);
    }
}
