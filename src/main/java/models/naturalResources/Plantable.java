package models.naturalResources;

import models.Updatable;
import models.enums.Season;

import java.util.ArrayList;

public interface Plantable extends Updatable {
    void growStage();
    void setFertilized(boolean fertilized);
    void setFertilizerName(String fertilizerName);
    String getName();
    int getRemainingTime();
    int getCurrentStage();
    boolean isFertilized();
    String getFertilizerName();
    boolean isWatered();
    int getRegrowthTime();

    void increaseRemainingRegrowthTime();
    ArrayList<Season> getSeasons();
}
