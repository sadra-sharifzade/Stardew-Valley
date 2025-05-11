package models.tools;

import models.App;
import models.ObjectsRegistry;
import models.Result;
import models.User;
import models.enums.Season;
import models.livingThing.Fish;

public class FiberglassRod extends FishingPole {
    public FiberglassRod() {
        super(1800,900,0,"F","fiberglass rod");
    }

    @Override
    public Result use(User user) {
        Season season = App.getCurrentGame().getDateAndTime().getCurrentSeason();

        Fish fish = ObjectsRegistry.getRandomFish(season);

        double M =0;
        switch (App.getCurrentGame().getCurrentWeather()){
            case RAINY -> M = 1.2;
            case SUNNY -> M =1.5;
            case STORMY -> M =0.5;
            default -> M = 1;
        }

        double amount = Math.random() * M * (user.getFishingExperience() + 2);

        double quality = (Math.random() * (user.getFishingExperience() + 2) * 0.9 ) / (7 - M);

        double priceFactor = 0;

        if (quality >= 0 && quality < 0.5){
            priceFactor=1;
        }else if (quality >= 0.5 && quality < 0.7){
            priceFactor=1.25;
        }else if (quality >= 0.7 && quality < 0.9){
            priceFactor=1.5;
        }else if (quality >= 0.9){
            priceFactor=2;
        }

        int newPrice =(int) (fish.getSellPrice() * priceFactor);

        fish.setSellPrice(newPrice);

        if (!user.getInventory().addToInventory(fish.getName() , (int)amount)){
            return new Result(false, "inventory is full!");
        }

        return new Result(true, "you fish "+amount+ "of "+fish.getName()+"with quality of "+priceFactor);
    }

    @Override
    public int getEnergy(User user) {
        if (user.getFishingExperience() == 4){
            return 5;
        }
        return 6;
    }
}
