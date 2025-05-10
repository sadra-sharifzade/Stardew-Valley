package models.naturalResources;

import models.Updatable;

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
}
