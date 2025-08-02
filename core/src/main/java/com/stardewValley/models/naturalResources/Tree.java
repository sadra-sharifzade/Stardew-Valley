package com.stardewValley.models.naturalResources;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.App;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Ground;
import com.stardewValley.models.buildings.Greenhouse;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class Tree extends GameObject implements Plantable {
    private final Season season;
    private final String fruit;
    private final int regrowthTime;
    String source;
    ArrayList<Integer> stages = new ArrayList<>();
    boolean isWatered;
    int notWateredCount = 0;
    boolean isFertilized = false;
    String fertilizerName;
    private int remainingRegrowthTime;
    String texturePath;


    public Tree(String representation, String name, Season season,
                String fruit,
                int regrowthTime, String source) {
        super(0, 0, 0, representation, name);
        this.season = season;
        this.fruit = fruit;
        this.regrowthTime = regrowthTime;
        this.remainingRegrowthTime = regrowthTime;
        stages.add(7);
        stages.add(7);
        stages.add(7);
        stages.add(7);
        this.source = source;
        texturePath = representation;
    }

    public int getRemainingRegrowthTime() {return remainingRegrowthTime;}

    public void setRemainingRegrowthTime(int remainingRegrowthTime) {
        this.remainingRegrowthTime = remainingRegrowthTime;
    }

    @Override
    public GameObject clone() {
        Tree cloned = new Tree(this.texturePath, this.name, this.season, this.fruit, this.regrowthTime, this.source);
        cloned.isWatered = this.isWatered;
        cloned.isFertilized = this.isFertilized;
        cloned.fertilizerName = this.fertilizerName;
        cloned.notWateredCount = this.notWateredCount;
        cloned.remainingRegrowthTime = this.remainingRegrowthTime;
        cloned.stages = new ArrayList<>(this.stages);
        return cloned;
    }    @Override
    public ArrayList<Season> getSeasons() {
        ArrayList<Season> seasons = new ArrayList<>();
        seasons.add(season);
        return seasons;
    }

    public Season getSeason() {return season;}    public boolean isWatered() {return isWatered;}

    public String getFruit() {return fruit;}    public void setWatered(boolean watered) {isWatered = watered;}

    public void growStage() {
        int t;
        if ((t = getCurrentStage()) != 0) stages.set(t - 1, stages.get(t - 1) - 1);
    }    public boolean isFertilized() {return isFertilized;}

    public String getSource() {return source;}    public String getFertilizerName() {return fertilizerName;}

    @Override
    public Sprite getSprite() {
        Sprite sprite1 = super.getSprite();
        sprite1.setSize(TILE_SIZE*1.5f,3*TILE_SIZE);
        return sprite1;
    }

    @Override
    public void update() {
        if (isWatered() || ((ClientGameController.game.getCurrentWeather().equals(Weather.RAINY) ||
                ClientGameController.game.getCurrentWeather().equals(Weather.STORMY)) &&
                !(ClientGameController.game.getGameMap().getTile(x, y).getArea() instanceof Greenhouse))) {
            growStage();
        } else {
            notWateredCount++;
            if (notWateredCount == 2) {
                ClientGameController.game.getGameMap().setGameObject(x, y, "empty");
                ClientGameController.game.getGameMap().setGround(x, y, Ground.SOIL);
            }
        }
        isWatered = false;
        if (isFertilized) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            isWatered = switch (fertilizerName) {
                case "deluxe retaining soil" -> true;
                case "basic retaining soil" -> random.nextBoolean() && random.nextBoolean();
                case "quality retaining soil" -> random.nextBoolean();
                default -> false;
            };
        }
        if (remainingRegrowthTime != 0) remainingRegrowthTime--;
    }    @Override
    public void increaseRemainingRegrowthTime() {
        remainingRegrowthTime++;
    }







    public int getRegrowthTime() {return regrowthTime;}

    public int getRemainingTime() {
        int sum = 0;
        for (int i : stages) {
            sum += i;
        }
        return sum;
    }

    @Override
    public void setFertilized(boolean fertilized) {
        isFertilized = fertilized;
    }

    @Override
    public void setFertilizerName(String fertilizerName) {
        this.fertilizerName = fertilizerName;
    }

    public int getCurrentStage() {
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i) != 0) return i + 1;
        }
        return 0;
    }






}
