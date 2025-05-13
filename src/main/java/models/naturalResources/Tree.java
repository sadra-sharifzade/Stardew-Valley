package models.naturalResources;

import com.badlogic.gdx.graphics.g3d.Model;
import models.App;
import models.GameObject;
import models.Ground;
import models.Updatable;
import models.buildings.Greenhouse;
import models.enums.Season;
import models.enums.Weather;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Tree extends GameObject implements Plantable {
    private Season season;
    String source;
    ArrayList<Integer> stages = new ArrayList<>();
    private String fruit;
    private final int regrowthTime;
    private int remainingRegrowthTime;
    boolean isWatered;
    int notWateredCount = 0;
    boolean isFertilized = false;
    String fertilizerName;


    public int getRemainingRegrowthTime() {return remainingRegrowthTime;}

    public void setRemainingRegrowthTime(int remainingRegrowthTime) {
        this.remainingRegrowthTime = remainingRegrowthTime;
    }
    @Override
    public GameObject clone() {
        Tree cloned = new Tree(this.representation,this.name,this.season,this.fruit,this.regrowthTime,this.source);
        cloned.isWatered = this.isWatered;
        cloned.isFertilized = this.isFertilized;
        cloned.fertilizerName = this.fertilizerName;
        cloned.notWateredCount = this.notWateredCount;
        cloned.remainingRegrowthTime = this.remainingRegrowthTime;
        cloned.stages = new ArrayList<>(this.stages);
        return cloned;
    }

    @Override
    public ArrayList<Season> getSeasons() {
        ArrayList<Season> seasons = new ArrayList<>();
        seasons.add(season);
        return seasons;
    }

    public boolean isWatered() {return isWatered;}

    public void setWatered(boolean watered) {isWatered = watered;}

    public boolean isFertilized() {return isFertilized;}

    public String getFertilizerName() {return fertilizerName;}

    @Override
    public void increaseRemainingRegrowthTime() {
        remainingRegrowthTime++;
    }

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
    }

    public Season getSeason() {return season;}

    public String getFruit() {return fruit;}

    public int getRegrowthTime() {return regrowthTime;}
    public int getRemainingTime(){
        int sum = 0;
        for (int i: stages) {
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

    public int getCurrentStage(){
        for (int i = 0; i < stages.size(); i++) {
            if (stages.get(i)!=0) return i+1;
        }
        return 0;
    }
    public void growStage() {
        int t;
        if ((t = getCurrentStage()) != 0)stages.set(t-1,stages.get(t-1)-1);
    }

    public String getSource() {return source;}

    @Override
    public void update() {
        if (isWatered() || ((App.getCurrentGame().getCurrentWeather().equals(Weather.RAINY) || App.getCurrentGame().getCurrentWeather().equals(Weather.STORMY))&& !(App.getCurrentGame().getGameMap().getTile(x,y).getArea() instanceof Greenhouse))) {
            growStage();
        } else {
            notWateredCount++;
            if (notWateredCount == 2) {
                App.getCurrentGame().getGameMap().setGameObject(x, y, "empty");
                App.getCurrentGame().getGameMap().setGround(x, y, Ground.SOIL);
            }
        }
        isWatered = false;
        if (isFertilized){
            ThreadLocalRandom random = ThreadLocalRandom.current();
            isWatered = switch (fertilizerName){
                case "deluxe retaining soil" -> true;
                case "basic retaining soil" -> random.nextBoolean() && random.nextBoolean();
                case "quality retaining soil" -> random.nextBoolean();
                default -> false;
            };
        }
        if (remainingRegrowthTime!=0) remainingRegrowthTime--;
    }
}
