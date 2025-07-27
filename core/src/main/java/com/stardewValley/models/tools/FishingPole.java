package com.stardewValley.models.tools;

import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.livingThing.Fish;

public abstract class FishingPole extends GameObject {
    double poleCoefficient;

    public FishingPole(int shopPrice, int sellPrice, int energy, String representation, String name) {
        super(shopPrice, sellPrice, energy, representation, name);
    }

    public Result use(Player player) {
        Season season = ClientGameController.game.getDateAndTime().getCurrentSeason();

        Fish fish = ObjectsRegistry.getRandomFish(season, player);

        double M = 0;
        switch (ClientGameController.game.getCurrentWeather()) {
            case RAINY -> M = 1.2;
            case SUNNY -> M = 1.5;
            case STORMY -> M = 0.5;
            default -> M = 1;
        }

        int amount = (int) (Math.random() * M * (player.getFishingExperience() + 2));

        double quality = (Math.random() * (player.getFishingExperience() + 2) * poleCoefficient) / (7 - M);

        double priceFactor = 0;

        if (quality >= 0 && quality < 0.5) {
            priceFactor = 1;
        } else if (quality >= 0.5 && quality < 0.7) {
            priceFactor = 1.25;
        } else if (quality >= 0.7 && quality < 0.9) {
            priceFactor = 1.5;
        } else if (quality >= 0.9) {
            priceFactor = 2;
        }

        int newPrice = (int) (fish.getSellPrice() * priceFactor);

        fish.setSellPrice(newPrice);

        if (!player.getInventory().addToInventory(fish.getName(), amount)) {
            return new Result(false, "inventory is full!");
        }

        return new Result(true, "you fish " + amount + " of " + fish.getName() + " with quality of " + priceFactor);
    }

    public abstract int getEnergy(Player player);
}
