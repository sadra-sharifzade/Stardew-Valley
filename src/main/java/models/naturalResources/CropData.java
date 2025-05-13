package models.naturalResources;

import models.enums.Season;

import java.util.ArrayList;

public class CropData {
    ArrayList<Integer> stages;
    String source;
    int totalHarvestTime;
    boolean isOneTime;
    int regrowthTime;
    ArrayList<Season> seasons;
    boolean canBecomeGiant;

    public CropData(String source,ArrayList<Integer> stages, int totalHarvestTime, boolean isOneTime, int regrowthTime, ArrayList<Season> seasons,
                    boolean canBecomeGiant) {
        this.source = source;
        this.stages = stages;
        this.totalHarvestTime = totalHarvestTime;
        this.isOneTime = isOneTime;
        this.regrowthTime = regrowthTime;
        this.seasons = seasons;
        this.canBecomeGiant = canBecomeGiant;
    }

    public ArrayList<Integer> getStages() {return stages;}

    public int getTotalHarvestTime() {return totalHarvestTime;}

    public boolean isOneTime() {return isOneTime;}

    public int getRegrowthTime() {return regrowthTime;}

    public ArrayList<Season> getSeasons() {return seasons;}

    public boolean isCanBecomeGiant() {return canBecomeGiant;}

    public void setStages(ArrayList<Integer> stages) {this.stages = stages;}

    public void setTotalHarvestTime(int totalHarvestTime) {this.totalHarvestTime = totalHarvestTime;}

    public void setOneTime(boolean oneTime) {isOneTime = oneTime;}

    public void setRegrowthTime(int regrowthTime) {this.regrowthTime = regrowthTime;}

    public void setSeasons(ArrayList<Season> seasons) {this.seasons = seasons;}

    public void setCanBecomeGiant(boolean canBecomeGiant) {this.canBecomeGiant = canBecomeGiant;}
}
