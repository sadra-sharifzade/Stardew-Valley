package com.stardewValley.models.enums;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public enum Weather {
    SUNNY(new ArrayList<>(List.of(Season.SPRING, Season.SUMMER, Season.WINTER, Season.FALL)), 1),
    RAINY(new ArrayList<>(List.of(Season.SPRING, Season.SUMMER, Season.FALL)), 1.5),
    STORMY(new ArrayList<>(List.of(Season.SPRING, Season.SUMMER, Season.FALL)), 1.5),
    SNOWY(new ArrayList<>(List.of(Season.WINTER)), 2);
    private final ArrayList<Season> applicableSeasons;
    private final double toolUseCoefficient;

    Weather(ArrayList<Season> applicableSeasons, double toolUseCoefficient) {
        this.applicableSeasons = applicableSeasons;
        this.toolUseCoefficient = toolUseCoefficient;
    }

    public static Weather getRandomWeather(Season season) {
        ArrayList<Weather> availableWeathers = new ArrayList<>();
        for (Weather weather : Weather.values()) {
            if (weather.applicableSeasons.contains(season)) {
                availableWeathers.add(weather);
            }
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return availableWeathers.get(random.nextInt(availableWeathers.size()));
    }

    public double getToolUseCoefficient() {return toolUseCoefficient;}
}
