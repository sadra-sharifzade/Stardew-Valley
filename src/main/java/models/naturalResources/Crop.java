package models.naturalResources;

import models.GameObject;
import models.Updatable;
import models.enums.Season;

import java.util.ArrayList;

public class Crop extends GameObject implements Updatable {
    CropData cropData;
    boolean isWatered;
    boolean isFertilized = false;
    String fertilizerName = "";

    public Crop(int shopPrice, int sellPrice, int energy, String representation, String name, CropData cropData) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.cropData = cropData;
    }

    public String getFertilizerName() {return fertilizerName;}

    public void setFertilizerName(String fertilizerName) {this.fertilizerName = fertilizerName;}

    public boolean isWatered() {return isWatered;}

    public void setWatered(boolean watered) {isWatered = watered;}

    public boolean isFertilized() {return isFertilized;}

    public void setFertilized(boolean fertilized) {isFertilized = fertilized;}

    public CropData getCropData() {return cropData;}
    public ArrayList<Integer> getStages() {return cropData.getStages();}
    public String getSource(){return cropData.source;}

    public int getTotalHarvestTime() {return cropData.getTotalHarvestTime();}

    public boolean isOneTime() {return cropData.isOneTime();}

    public int getRegrowthTime() {return cropData.getRegrowthTime();}

    public ArrayList<Season> getSeasons() {return cropData.getSeasons();}

    public boolean isCanBecomeGiant() {return cropData.isCanBecomeGiant();}

    public void setStages(ArrayList<Integer> stages) {this.cropData.stages = stages;}

    public void setTotalHarvestTime(int totalHarvestTime) {this.cropData.totalHarvestTime = totalHarvestTime;}

    public void setOneTime(boolean oneTime) {this.cropData.setOneTime(oneTime);}

    public void setRegrowthTime(int regrowthTime) {this.cropData.regrowthTime = regrowthTime;}

    public void setSeasons(ArrayList<Season> seasons) {this.cropData.seasons = seasons;}

    public void setCanBecomeGiant(boolean canBecomeGiant) {this.cropData.canBecomeGiant = canBecomeGiant;}
    public int getRemainingTime(){
        int sum = 0;
        for (int i: getStages()) {
            sum += i;
        }
        return getTotalHarvestTime()-sum;
    }
    public int getCurrentStage(){
        for (int i = 0; i < getStages().size(); i++) {
            if (getStages().get(i)!=0) return i;
        }

    }

    @Override
    public void update() {

    }
}
