package com.stardewValley.models.naturalResources;

import com.stardewValley.models.Updatable;
import com.stardewValley.models.enums.Season;

import java.util.ArrayList;

public interface Plantable extends Updatable {
    void growStage();

    String getName();

    int getRemainingTime();

    int getCurrentStage();

    boolean isFertilized();

    void setFertilized(boolean fertilized);

    String getFertilizerName();

    void setFertilizerName(String fertilizerName);

    boolean isWatered();

    int getRegrowthTime();

    void increaseRemainingRegrowthTime();

    ArrayList<Season> getSeasons();
}
