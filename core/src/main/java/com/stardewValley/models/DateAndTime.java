package models;

import controllers.GameMenuController;
import models.buildings.Area;
import models.buildings.Building;
import models.buildings.Quarry;
import models.buildings.Shop;
import models.enums.Season;
import models.enums.Weather;

import java.util.concurrent.ThreadLocalRandom;

public class DateAndTime {
    private Season currentSeason;
    private int hour; //9 to 22
    private int day;//1 to 28
    private DayOfWeek dayOfWeek;

    public DateAndTime() {
        this.currentSeason = Season.SPRING;
        this.day = 1;
        this.hour = 9;
        this.dayOfWeek = DayOfWeek.MONDAY;
    }

    public void nextHour(Game game) {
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
        for (User user : game.getPlayers()) {
            if (game.getCurrentWeather().equals(Weather.STORMY)) {
                for (int i = 0; i < 3; i++) {
                    int x = user.getFarm().getX() + random.nextInt(0, user.getFarm().getWidth());
                    int y = user.getFarm().getY() + random.nextInt(0, user.getFarm().getHeight());
                    GameMenuController.cheatThor(x, y);
                }
            }
            for (Quarry quarry : user.getFarm().getQuarries()) {
                for (int i = 0; i < 6; i++) {
                    int x = quarry.getX() + random.nextInt(0, quarry.getWidth());
                    int y = quarry.getY() + random.nextInt(0, quarry.getHeight());
                    if (map.getGameObject(x, y).getName().equals("empty")) {
                        map.setGameObject(x, y, ObjectsRegistry.getRandomForagingMineral());
                    }
                }
            }
            for (int i = user.getFarm().getX(); i < user.getFarm().getX() + user.getFarm().getWidth(); i++) {
                for (int j = user.getFarm().getY(); j < user.getFarm().getY() + user.getFarm().getHeight(); j++) {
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
        GameMenuController.crowAttack();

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

    private enum DayOfWeek {
        MONDAY,
        TUESDAY,
        WEDNESDAY,
        THURSDAY,
        FRIDAY,
        SATURDAY,
        SUNDAY;

        public DayOfWeek next() {
            DayOfWeek[] vals = values();
            return vals[(ordinal() + 1) % vals.length];
        }

    }

}
