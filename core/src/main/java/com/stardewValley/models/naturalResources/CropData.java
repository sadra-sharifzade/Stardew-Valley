package com.stardewValley.models.naturalResources;

import com.stardewValley.models.enums.Season;

import java.util.ArrayList;

public class CropData {
    ArrayList<Integer> stages;
    String source;
    int totalHarvestTime;
    boolean isOneTime;
    int regrowthTime;
    ArrayList<Season> seasons;
    boolean canBecomeGiant;

    public CropData(String source, ArrayList<Integer> stages, int totalHarvestTime, boolean isOneTime, int regrowthTime,
                    ArrayList<Season> seasons,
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

    public void setStages(ArrayList<Integer> stages) {this.stages = stages;}

    public int getTotalHarvestTime() {return totalHarvestTime;}

    public void setTotalHarvestTime(int totalHarvestTime) {this.totalHarvestTime = totalHarvestTime;}

    public boolean isOneTime() {return isOneTime;}

    public void setOneTime(boolean oneTime) {isOneTime = oneTime;}

    public int getRegrowthTime() {return regrowthTime;}

    public void setRegrowthTime(int regrowthTime) {this.regrowthTime = regrowthTime;}

    public ArrayList<Season> getSeasons() {return seasons;}

    public void setSeasons(ArrayList<Season> seasons) {this.seasons = seasons;}

    public boolean isCanBecomeGiant() {return canBecomeGiant;}

    public void setCanBecomeGiant(boolean canBecomeGiant) {this.canBecomeGiant = canBecomeGiant;}
}
