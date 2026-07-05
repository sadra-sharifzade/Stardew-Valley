package com.stardewValley.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.models.Ground;
import com.stardewValley.models.ObjectsRegistry;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;
import com.stardewValley.models.naturalResources.Crop;

import java.util.*;

public class GameAssetManager {
    private static GameAssetManager instance = new GameAssetManager();
    private Skin skin = new Skin(Gdx.files.internal("assets/skin/pixthulhu-ui.json"));
    public static GameAssetManager getInstance() {return instance;}
    public Skin getSkin() {return skin;}
    public HashMap<String,Texture> textures = new HashMap<>();
    public static Texture backgroundTexture = new Texture(Gdx.files.internal("assets/textures/background.png"));
    private HashMap<String,Animation<TextureRegion>> characterAnimations = new HashMap<>();
    private HashMap<String,HashMap<String,Animation<TextureRegion>>> NPCAnimations = new HashMap<>();
    private HashMap<String,Texture> buildingTextures = new HashMap<>();
    private Animation<TextureRegion> rainAnimation;
    private Array<TextureRegion> snowFlakes;
    private HashMap<String,ArrayList<TextureRegion>> cropStages;
    private Animation<TextureRegion> harvestAnimation;
    private HashMap<Weather,Texture> weatherTextures;
    private HashMap<Season,Texture> seasonTextures;
    private HashMap<String,HashMap<String,Texture>> groundTextures;
    private Texture trashTexture;
    private Texture eatTexture;
    private Texture fridgeTexture;
    private Texture giftTexture;
    private Texture freeTileTexture;
    GameAssetManager(){
        textures.put("general",new Texture(Gdx.files.internal("assets/textures/general.png")));
        loadAnimations();
        loadBuildings();
    }

    private void loadAnimations() {
        int dir = 0;
        Texture playerTexture = new Texture(Gdx.files.internal("assets/animations/characterAnimation.png"));
        TextureRegion[][] player = TextureRegion.split(playerTexture, 16, 32);

        for (String direction: new String[] {"walkDown", "walkRight", "walkUp","walkLeft"}) {
            TextureRegion[] animationFrames = new TextureRegion[4];
            for (int i = 0; i < 4; i++) {
                animationFrames[i] = player[dir][i];
            }
            characterAnimations.put(direction,new Animation<>(0.3f, animationFrames));
            HashMap<String,Animation<TextureRegion>> animations = new HashMap<>();
            for (String name: new String[] {"Sebastian", "Abigail", "Leah", "Harvey","Robin"}) {
                TextureRegion[] animationFramess = new TextureRegion[4];
                Texture texture = new Texture(Gdx.files.internal("assets/animations/"+name+"Animation.png"));
                TextureRegion[][] npc = TextureRegion.split(texture, 16, 32);
                for (int i = 0; i < 4; i++) {
                    animationFramess[i]=npc[dir][i];
                }
                animations.put(name,new Animation<>(0.3f, animationFramess));
            }
            NPCAnimations.put(direction,animations);


            dir++;

        }
    }
    private void loadBuildings() {
        for (String buildingName: new String[] {"barn","blacksmith","carpenter shop","coop","fish shop","home","greenhouse","joja mart","marnie ranch","NPC home","pierre general store","stardrop saloon"}) {
            buildingTextures.put(buildingName,new Texture(Gdx.files.internal("assets/textures/buildings/"+buildingName+".png")));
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
        textures.put(fileName,new Texture(Gdx.files.internal("assets/textures/"+fileName+".png")));
    }

    public Texture getTexture(String representation) {
        return textures.get(representation);
    }



    public Animation<TextureRegion> getCharacterAnimation(String direction) {
        return characterAnimations.get(direction);
    }

    public Texture getBuildingTexture(String name) {
        return buildingTextures.get(name);
    }

    public Animation<TextureRegion> getNPCAnimation(String name, String direction) {
        return NPCAnimations.get(direction).get(name);
    }

    public Animation<TextureRegion> getRainSplashAnimation() {
        TextureRegion[] animationFrames = null;
        if (rainAnimation == null) {
            Texture rains = new Texture(Gdx.files.internal("assets/animations/rainSplashAnimation.png"));
            TextureRegion[][] rain = TextureRegion.split(rains, 16, 16);
            animationFrames = new TextureRegion[4];
            for (int i = 0; i < 4; i++) {
                animationFrames[i] = rain[0][i];
            }
            rainAnimation = new Animation<>(0.3f, animationFrames);
        }
        return rainAnimation;
    }

    public Array<TextureRegion> getSnowFlakes() {
        if (snowFlakes == null) {
            snowFlakes = new Array<>();
            Texture snows = new Texture(Gdx.files.internal("assets/textures/snowflakes.png"));
            TextureRegion[][] rain = TextureRegion.split(snows, 9, 9);
            for (int i = 0; i < 6; i++) {
                for (int j = 0; j < 3; j++) {
                    snowFlakes.add(new TextureRegion(rain[j][i]));
                }
            }
        }
        return snowFlakes;
    }

    public ArrayList<TextureRegion> getCropStages(String name) {
        if (cropStages == null) {
            cropStages = new HashMap<>();
            for (Object obj : ObjectsRegistry.registry.values()){
                if (obj instanceof Crop crop){
                    cropStages.put(crop.getName(),loadCropStages(crop.getName()));
                }
            }
        }
        return cropStages.get(name);
    }
    private ArrayList<TextureRegion> loadCropStages(String filename) {
        Texture texture = new Texture(Gdx.files.internal("assets/textures/crops/" + filename + ".png"));
        int stageWidth = 16;
        int stageHeight = texture.getHeight();

        int numStages = texture.getWidth() / stageWidth;

        ArrayList<TextureRegion> stages = new ArrayList<>();
        for (int i = 0; i < numStages; i++) {
            TextureRegion region = new TextureRegion(texture, i * stageWidth, 0, stageWidth, stageHeight);
            stages.add(region);
        }

        return stages;
    }

    public Animation<TextureRegion> getHarvestAnimation() {
        TextureRegion[] animationFrames = null;
        if (harvestAnimation == null) {
            Texture harvests = new Texture(Gdx.files.internal("assets/animations/harvestingAnimation.png"));
            TextureRegion[][] h = TextureRegion.split(harvests, 16, 16);
            animationFrames = new TextureRegion[7];
            for (int i = 0; i < 7; i++) {
                animationFrames[i] = h[0][i];
            }
            harvestAnimation = new Animation<>(0.3f, animationFrames);
        }
        return harvestAnimation;
    }

    public Texture getWeatherTexture(Weather currentWeather) {
        if (weatherTextures==null){
            weatherTextures = new HashMap<>();
            for (Weather weather : Weather.values()) {
                weatherTextures.put(weather,new Texture(Gdx.files.internal("assets/textures/clock/"+weather.name().toLowerCase()+".png")));
            }
        }
        return weatherTextures.get(currentWeather);
    }


    public Texture getSeasonTexture(Season currentSeason) {
        if (seasonTextures==null){
            seasonTextures = new HashMap<>();
            for (Season season : Season.values()) {
                if(!season.equals(Season.SPECIAL))seasonTextures.put(season,new Texture(Gdx.files.internal("assets/textures/clock/"+season.name().toLowerCase()+".png")));
            }
        }
        return seasonTextures.get(currentSeason);
    }

    public Texture getGroundTexture(String name, String season) {
        if (groundTextures==null){
            groundTextures = new HashMap<>();
            for (Ground ground : Ground.values()) {
                HashMap<String,Texture> seasonTextures = new HashMap<>();
                for (Season season1 : Season.values()) {
                    if(!season1.equals(Season.SPECIAL))seasonTextures.put(season1.name().toLowerCase(),new Texture(Gdx.files.internal("assets/textures/ground/"+ground.name().toLowerCase()+"_"+season1.name().toLowerCase()+".png")));
                }
                groundTextures.put(ground.name().toLowerCase(),seasonTextures);
            }
        }
        return groundTextures.get(name.toLowerCase()).get(season);
    }

    public Texture getTrashTexture() {
        if (trashTexture == null) {
            trashTexture = new Texture(Gdx.files.internal("assets/textures/trash.png"));
        }
        return trashTexture;
    }
    public Texture getEatTexture(){
        if (eatTexture == null) {
            eatTexture = new Texture(Gdx.files.internal("assets/textures/Girl-Eating-Food.png"));
        }
        return eatTexture;
    }
    public Texture getFridgeTexture(){
        if (fridgeTexture == null) {
            fridgeTexture = new Texture(Gdx.files.internal("assets/textures/fridge.png"));
        }
        return fridgeTexture;
    }
    public Texture getGiftTexture(){
        if (giftTexture == null) {
            giftTexture = new Texture(Gdx.files.internal("assets/textures/gifts.png"));
        }
        return giftTexture;
    }

    public Texture getFreeTileTexture() {
        if (freeTileTexture == null){
            freeTileTexture = new Texture(Gdx.files.internal("assets/textures/free_tile.png"));
        }
        return freeTileTexture;
    }
}
