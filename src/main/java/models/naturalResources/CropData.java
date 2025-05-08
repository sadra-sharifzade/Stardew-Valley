package models.naturalResources;

import models.enums.Season;

import java.util.ArrayList;

public class CropData {
    ArrayList<Integer> stages;
    int totalHarvestTime;
    boolean isOneTime;
    int regrowthTime;
    ArrayList<Season> seasons;
    boolean canBecomeGiant;

    public CropData(ArrayList<Integer> stages, int totalHarvestTime, boolean isOneTime, int regrowthTime, ArrayList<Season> seasons,
                    boolean canBecomeGiant) {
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
}
