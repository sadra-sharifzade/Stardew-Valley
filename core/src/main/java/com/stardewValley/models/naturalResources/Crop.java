package com.stardewValley.models.naturalResources;

import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.App;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Ground;
import com.stardewValley.models.buildings.Greenhouse;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;

public class Crop extends GameObject implements Plantable {
    CropData cropData;
    boolean isWatered;
    boolean isFertilized = false;
    String fertilizerName = "";
    short notWateredCount;
    int remainingRegrowthTime = 0;
    ArrayList<Integer> stages;
    String texturePath;

    public Crop(int shopPrice, int sellPrice, int energy, String representation, String name, CropData cropData) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.cropData = cropData;
        this.stages = cropData.getStages();
        texturePath = representation;
    }

    @Override
    public GameObject clone() {
        Crop cloned =
                new Crop(this.shopPrice, this.sellPrice, this.energy, this.texturePath, this.name, this.cropData);
        cloned.isWatered = this.isWatered;
        cloned.isFertilized = this.isFertilized;
        cloned.fertilizerName = this.fertilizerName;
        cloned.notWateredCount = this.notWateredCount;
        cloned.remainingRegrowthTime = this.remainingRegrowthTime;
        cloned.stages = new ArrayList<>(this.stages); // <-- deep copy of the list
        return cloned;
    }

    public CropData getCropData() {return cropData;}    @Override
    public void increaseRemainingRegrowthTime() {
        remainingRegrowthTime++;
    }

    public ArrayList<Integer> getStages() {return stages;}    public String getFertilizerName() {return fertilizerName;}

    public void setStages(ArrayList<Integer> stages) {this.cropData.stages = stages;}    public void setFertilizerName(String fertilizerName) {this.fertilizerName = fertilizerName;}

    public String getSource() {return cropData.source;}    public boolean isWatered() {return isWatered;}

    public int getTotalHarvestTime() {return cropData.getTotalHarvestTime();}    public void setWatered(boolean watered) {isWatered = watered;}

    public void setTotalHarvestTime(int totalHarvestTime) {this.cropData.totalHarvestTime = totalHarvestTime;}    public boolean isFertilized() {return isFertilized;}

    public boolean isOneTime() {return cropData.isOneTime();}    public void setFertilized(boolean fertilized) {isFertilized = fertilized;}

    public void setOneTime(boolean oneTime) {this.cropData.setOneTime(oneTime);}

    public boolean isCanBecomeGiant() {return cropData.isCanBecomeGiant();}

    public void setCanBecomeGiant(boolean canBecomeGiant) {this.cropData.canBecomeGiant = canBecomeGiant;}

    public int getRemainingRegrowthTime() {return remainingRegrowthTime;}

    public void setRemainingRegrowthTime(int remainingRegrowthTime) {
        this.remainingRegrowthTime = remainingRegrowthTime;
    }

    public void growStage() {
        int t;
        if ((t = getCurrentStage()) != 0) stages.set(t - 1, stages.get(t - 1) - 1);

    }    public int getRegrowthTime() {return cropData.getRegrowthTime();}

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

    }    public ArrayList<Season> getSeasons() {return cropData.getSeasons();}









    public void setRegrowthTime(int regrowthTime) {this.cropData.regrowthTime = regrowthTime;}

    public void setSeasons(ArrayList<Season> seasons) {this.cropData.seasons = seasons;}



    public int getRemainingTime() {
        int sum = 0;
        for (int i : stages) {
            sum += i;
        }
        return sum;
    }

    public int getCurrentStage() {
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i) != 0) return i + 1;
        }
        return 0;
    }








}
