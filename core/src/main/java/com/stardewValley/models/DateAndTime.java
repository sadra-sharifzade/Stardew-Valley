package com.stardewValley.models;

import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.client.controllers.GameMenuController;
import com.stardewValley.models.buildings.Area;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Quarry;
import com.stardewValley.models.buildings.Shop;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DateAndTime {
    private Season currentSeason;
    private int minute; // 00 to 60
    private int hour; //9 to 22
    private int day;//1 to 28
    private DayOfWeek dayOfWeek;

    public DateAndTime() {
        this.currentSeason = Season.SPRING;
        this.day = 1;
        this.hour = 9;
        this.minute = 0;
        this.dayOfWeek = DayOfWeek.MON;
    }

    public void addMinute() {
        minute++;
        if (minute >= 60) {
            minute = 0;
            nextHour();
        }
    }

    public void nextHour() {
        Game game = ClientGameController.game;
        hour++;
        game.updateByHour();
        if (hour == 23) {
            hour = 9;
            nextDay(game);
        }
        GameClient.send("changeTime", hour);
    }

    public void nextHour2(Game game) {
        hour++;
        game.updateByHour();
        if (hour == 23) {
            hour = 9;
            nextDay(game);
        }
    }

    public void nextDay(Game game) {
        day++;
        dayOfWeek = dayOfWeek.next();
        game.updateByDay();
        game.setCurrentWeather(game.getNextDayWeather());
        game.setNextDayWeather(Weather.getRandomWeather(currentSeason));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        GameMap map = game.getGameMap();
        for (Player player : game.getPlayers()) {
            if (game.getCurrentWeather().equals(Weather.STORMY)) {
                for (int i = 0; i < 3; i++) {
                    int x = player.getFarm().getX() + random.nextInt(0, player.getFarm().getWidth());
                    int y = player.getFarm().getY() + random.nextInt(0, player.getFarm().getHeight());
                }
            }
            for (Quarry quarry : player.getFarm().getQuarries()) {
                for (int i = 0; i < 6; i++) {
                    int x = quarry.getX() + random.nextInt(0, quarry.getWidth());
                    int y = quarry.getY() + random.nextInt(0, quarry.getHeight());
                    if (map.getGameObject(x, y).getName().equals("empty")) {
                        map.setGameObject(x, y, ObjectsRegistry.getRandomForagingMineral());
                    }
                }
            }
            for (int i = player.getFarm().getX(); i < player.getFarm().getX() + player.getFarm().getWidth(); i++) {
                for (int j = player.getFarm().getY(); j < player.getFarm().getY() + player.getFarm().getHeight(); j++) {
                    if (map.getGameObject(i, j).getName().equalsIgnoreCase("empty") && random.nextDouble() <= 0.01) {
                        Ground ground = map.getGround(i, j);
                        if (ground.equals(Ground.PLOWED_SOIL)) {
                            map.setGameObject(i, j, ObjectsRegistry.getRandomForagingSeed(currentSeason));
                        } else if (ground.equals(Ground.SOIL)) {
                            map.setGameObject(i, j, ObjectsRegistry.getRandomForagingCrop(currentSeason));
                        }
                    }
                }
            }
        }
        for (Area area : map.getAreas()) {
            if (area instanceof Quarry) {
                for (int i = 0; i < 6; i++) {
                    int x = area.getX() + random.nextInt(0, area.getWidth());
                    int y = area.getY() + random.nextInt(0, area.getHeight());
                    if (map.getGameObject(x, y).getName().equals("empty")) {
                        map.setGameObject(x, y, ObjectsRegistry.getRandomForagingMineral());
                    }
                }
            }
        }
        for (Building building : map.getBuildings()) {
            if (building instanceof Shop) {
                ((Shop) building).reset();
            }
        }

        if (day > 28) {
            day = 1;
            nextSeason();
        }

    }

    public void nextSeason() {
        currentSeason = currentSeason.next();
    }

    public Season getCurrentSeason() {return currentSeason;}

    public int getTime() {return hour;}

    public int getDay() {return day;}

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public enum DayOfWeek {
        MON,
        TUES,
        WED,
        THURS,
        FRI,
        SAT,
        SUN;

        public DayOfWeek next() {
            DayOfWeek[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }

    }

    public String getFormattedTime() {
        String ampm = (hour >= 12) ? "pm" : "am";
        int displayHour = hour % 12;
        if (displayHour == 0) displayHour = 12;
        return String.format("%02d:%02d %s", displayHour, minute, ampm);
    }
    public String getFormattedTime2() {
        return String.format("%s.%02d", dayOfWeek, day);
    }


}
