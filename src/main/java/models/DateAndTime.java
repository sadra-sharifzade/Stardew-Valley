package models;

import models.enums.Season;

public class DateAndTime {
    private Season currentSeason;
    private int hour; //9 to 22
    private int day;//1 to 28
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
        if(hour == 23){
            hour = 9;
            nextDay(game);
        }
    }
    public void nextDay(Game game) {
        day++;
        dayOfWeek = dayOfWeek.next();
        game.updateByDay();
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

}
