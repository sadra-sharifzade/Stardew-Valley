package models.naturalResources;

import com.badlogic.gdx.graphics.g3d.Model;
import models.GameObject;
import models.enums.Season;

public class Tree extends GameObject{
    private Season season;
    private final int growTime = 7;
    private final int numberOfStages=4;
    private String fruit;
    private int regrowthTime;
    private boolean isWatered;

    public Tree( String representation, String name, Season season,
                String fruit,
                int regrowthTime) {
        super(0, 0, 0, representation, name);
        this.season = season;
        this.fruit = fruit;
        this.regrowthTime = regrowthTime;
    }

    public boolean isWatered() {
        return isWatered;
    }

    public void setWatered(boolean watered) {
        isWatered = watered;
    }

    public Season getSeason() {return season;}

    public int getGrowTime() {return growTime;}

    public int getNumberOfStages() {return numberOfStages;}

    public String getFruit() {return fruit;}

    public int getRegrowthTime() {return regrowthTime;}
}
