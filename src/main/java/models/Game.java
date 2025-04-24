package models;

import models.enums.Weather;
import models.livingThing.Animal;
import models.livingThing.NPC;

import java.util.ArrayList;

public class Game {
    private static int idCounter = 1;
    private int id;
    private User owner = null;
    private ArrayList<User> players;
    private GameMap gameMap;
    private int turn;//0 up to number of players
    private DateAndTime dateAndTime;
    private Weather currentWeather;
    private Weather nextDayWeather;
    private ArrayList<Animal> animals;
    private ArrayList<NPC> NPCs;
    private Object[] updateByTimeObjects;
    private Object[] updateByDayObjects;
    private boolean gameDeletion;

    public boolean isGameDeletion() {return gameDeletion;}
    public void increaseTurn() {
        turn = (turn + 1) % players.size();
    }
    public void setGameDeletion(boolean gameDeletion) {this.gameDeletion = gameDeletion;}

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public User getOwner() {return owner;}

    public void setOwner(User owner) {this.owner = owner;}

    private void thor(){
        if (currentWeather == Weather.STORMY){

        }
    }
    private void startGame(){
        while(true){

        }
    }
    public User getCurrentPlayer(){
        return players.get(turn);
    }
    public ArrayList<User> getPlayers() {return players;}
    public Game(ArrayList<User> players) {
        this.players = players;
    }
    public Game(){
        return;
    }
    public GameMap getGameMap() {return gameMap;}

    public void setGameMap(GameMap gameMap) {this.gameMap = gameMap;}

    public int getTurn() {return turn;}

    public void setTurn(int turn) {this.turn = turn;}

    public DateAndTime getDateAndTime() {return dateAndTime;}

    public void setDateAndTime(DateAndTime dateAndTime) {this.dateAndTime = dateAndTime;}

    public Weather getCurrentWeather() {return currentWeather;}

    public void setCurrentWeather(Weather currentWeather) {this.currentWeather = currentWeather;}

    public ArrayList<Animal> getAnimals() {return animals;}

    public ArrayList<NPC> getNPCs() {return NPCs;}

}
