package models;

import models.enums.Weather;
import models.livingThing.Animal;
import models.livingThing.NPC;

import java.util.ArrayList;

public class Game {
    private static int idCounter = 1;
    private final int id;
    private User owner = null;
    private ArrayList<User> players = new ArrayList<>();
    private GameMap gameMap = new GameMap();
    private int turn;//0 up to number of players
    private DateAndTime dateAndTime = new DateAndTime();
    private Weather currentWeather = Weather.SUNNY;
    private Weather nextDayWeather = Weather.SUNNY;

    public Weather getNextDayWeather() {return nextDayWeather;}

    public void setNextDayWeather(Weather nextDayWeather) {this.nextDayWeather = nextDayWeather;}

    private ArrayList<Updatable> updateByTimeObjects = new ArrayList<>();
    private ArrayList<Updatable> updateByDayObjects = new ArrayList<>();
    private boolean gameDeletion;

    public boolean isGameDeletion() {return gameDeletion;}
    public void increaseTurn() {
        turn = (turn + 1) % players.size();
    }
    public void setGameDeletion(boolean gameDeletion) {this.gameDeletion = gameDeletion;}

    public int getId() {return id;}

    public User getOwner() {return owner;}

    public void setOwner(User owner) {this.owner = owner;}

    private void thor(){
        if (currentWeather == Weather.STORMY){

        }
    }
    public User getCurrentPlayer(){
        return players.get(turn);
    }
    public ArrayList<User> getPlayers() {return players;}
    public Game(ArrayList<User> players) {
        this.players = players;
        id = idCounter++;
    }

    public GameMap getGameMap() {return gameMap;}
    public void updateByHour(){
        for (Updatable u : updateByTimeObjects) {
            u.update();
        }
    }
    public void updateByDay(){
        for (User user: players) {
            user.setEnergy(user.getIsPassedOut()?150:200);
            user.setIsPassedOut(false);
            user.setTurnEnergy(0);
            user.setUpgradedToolToday(false);
        }
        for (Updatable u : updateByDayObjects) {
            u.update();
        }
    }
    public void setGameMap(GameMap gameMap) {this.gameMap = gameMap;}

    public int getTurn() {return turn;}

    public void setTurn(int turn) {this.turn = turn;}

    public DateAndTime getDateAndTime() {return dateAndTime;}

    public void setDateAndTime(DateAndTime dateAndTime) {this.dateAndTime = dateAndTime;}

    public Weather getCurrentWeather() {return currentWeather;}

    public void setCurrentWeather(Weather currentWeather) {this.currentWeather = currentWeather;}


    public User getUserByUsername(String username) {
        for (User player : players){
            if (player.getUsername().equals(username)){
                return player;
            }
        }
        return null;
    }

    public void addToUpdateByTimeObjects(Updatable updatable) {updateByTimeObjects.add(updatable);}
    public void addToUpdateByDayObjects(Updatable updatable) {updateByDayObjects.add(updatable);}
    public void removeFromUpdateByTimeObjects(Updatable updatable) {updateByTimeObjects.remove(updatable);}
    public void removeFromUpdateByDayObjects(Updatable updatable) {updateByDayObjects.remove(updatable);}

}
