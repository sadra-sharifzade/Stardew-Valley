package com.stardewValley.models;

import com.stardewValley.client.controllers.NPCController;
import com.stardewValley.models.enums.Weather;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.server.MainServer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class Game {
    static {
        try {
            Files.createDirectories(Paths.get("gamesData"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
    private static int idCounter = new File("./gamesData").listFiles().length + 1;
    private int id;
    private final ArrayList<Updatable> updateByTimeObjects = new ArrayList<>();
    private final ArrayList<Updatable> updateByDayObjects = new ArrayList<>();
    private Player owner = null;
    private ArrayList<Player> players = new ArrayList<>();
    private HashMap<Integer, Player> playersByConnectionId = new HashMap<>();
    private GameMap gameMap = new GameMap();
    private int turn;//0 up to number of players
    private DateAndTime dateAndTime = new DateAndTime();
    private Weather currentWeather = Weather.SUNNY;
    private Weather nextDayWeather = Weather.SUNNY;
    private boolean gameDeletion;
    private transient Set<Integer> remainingConnectionsToChooseMap = new HashSet<>();
    private short playersExitVote;
    private String exitPlayerUsername;
    private short forceTerminateVote;
    private int timerConnectionId = -1;
    private String publicChat = "";
    private ConcurrentHashMap<Player,Integer> isHomeInNight = new ConcurrentHashMap<>(); //0 don't know, 1 in home or fainted, 2 can walk home
    private transient ConcurrentHashMap<Player,Boolean> loadedGame = new ConcurrentHashMap<>();
    public ConcurrentHashMap<Player, Integer> getIsHomeInNight() {return isHomeInNight;}

    public String getPublicChat() {return publicChat;}
    public void addToPublicChat(String chat) {publicChat += "\n"+chat;}
    public boolean playerLoaded(int userId,int connectionId) {
        if (playersByConnectionId.size() == players.size()) playersByConnectionId.clear();
        for (Player player : players) {
            if (player.getUserID() == userId) {
                player.setConnectionId(connectionId);
                playersByConnectionId.put(connectionId, player);
                loadedGame.put(player,true);
                if (loadedGame.size() == players.size()) return true;
                break;
            }
        }
        return false;
    }
    public Game() {}

    public Game(HashMap<Integer, Player> playersByConnectionId) {
        for (Player player : playersByConnectionId.values()) {
            players.add(player);
            player.setGame(this);
            isHomeInNight.put(player,0);
        }
        ;
        this.playersByConnectionId = playersByConnectionId;
        for (Integer id : playersByConnectionId.keySet()) {
            remainingConnectionsToChooseMap.add(id.intValue());
        }
        id = idCounter++;
    }
    public void resetInHome(){
        for (Player player : players) {
            isHomeInNight.put(player,0);
        }
    }

    public void startExitVote(String username) {
        playersExitVote = 1;
        exitPlayerUsername = username;
    }

    public int getTimerConnectionId() {
        return timerConnectionId;
    }

    public void setTimerConnectionId(int timerConnectionId) {
        this.timerConnectionId = timerConnectionId;
    }

    public void addExitVote() {
        if (playersExitVote == 0) return;
        playersExitVote++;
        if (playersExitVote > players.size() / 2) {
            Player exit = null;
            for (Player player : players) {
                if (player.getUsername().equals(exitPlayerUsername)) {
                    exit = player;
                }
            }
            players.remove(exit);
            for (Integer id : playersByConnectionId.keySet()) {
                MainServer.send(id, "firedFromGame", exit.getConnectionId());
            }
            playersByConnectionId.remove(exit.getConnectionId());
            playersExitVote = 0;
            exitPlayerUsername = null;
        }
    }

    public Set<Integer> getRemainingConnectionsToChooseMap() {
        return remainingConnectionsToChooseMap;
    }

    public Player getPlayerByConnectionId(int connectionId) {return playersByConnectionId.get(connectionId);}

    public HashMap<Integer, Player> getPlayersByConnectionId() {return playersByConnectionId;}

    public Weather getNextDayWeather() {return nextDayWeather;}

    public void setNextDayWeather(Weather nextDayWeather) {this.nextDayWeather = nextDayWeather;}

    public boolean isGameDeletion() {return gameDeletion;}

    public void setGameDeletion(boolean gameDeletion) {this.gameDeletion = gameDeletion;}

    public void increaseTurn() {
        turn = (turn + 1) % players.size();
    }

    public int getId() {return id;}

    public Player getOwner() {return owner;}

    public void setOwner(Player owner) {this.owner = owner;}


    public Player getCurrentPlayer() {
        return players.get(turn);
    }

    public ArrayList<Player> getPlayers() {return players;}

    public GameMap getGameMap() {return gameMap;}

    public void setGameMap(GameMap gameMap) {this.gameMap = gameMap;}

    public void updateByHour() {
        for (Updatable u : updateByTimeObjects) {
            u.update();
        }
        NPCController.updateHour(this);
    }

    public void updateByDay() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (Player player : players) {
            player.setEnergy(player.getIsPassedOut() ? 150 : 200);
            player.setIsPassedOut(false);
            player.setUpgradedToolToday(false);
            for (String npc : player.getNpcGiveGift().keySet()) {
                if (random.nextBoolean() && player.getNpcGiveGift().get(npc)) {
                    player.getInventory().addToInventory(NPC.getByName(npc).getFavorites().get(0), 1);
                }
            }
        }
        for (Updatable u : updateByDayObjects) {
            u.update(this);
        }
    }

    public int getTurn() {return turn;}

    public void setTurn(int turn) {this.turn = turn;}

    public DateAndTime getDateAndTime() {return dateAndTime;}

    public void setDateAndTime(DateAndTime dateAndTime) {this.dateAndTime = dateAndTime;}

    public Weather getCurrentWeather() {return currentWeather;}

    public void setCurrentWeather(Weather currentWeather) {this.currentWeather = currentWeather;}


    public Player getUserByUsername(String username) {
        for (Player player : players) {
            if (player.getUsername().equals(username)) {
                return player;
            }
        }
        return null;
    }

    public void addToUpdateByTimeObjects(Updatable updatable) {updateByTimeObjects.add(updatable);}

    public void addToUpdateByDayObjects(Updatable updatable) {updateByDayObjects.add(updatable);}

    public void removeFromUpdateByTimeObjects(Updatable updatable) {updateByTimeObjects.remove(updatable);}

    public void removeFromUpdateByDayObjects(Updatable updatable) {updateByDayObjects.remove(updatable);}

    public void changePlayerConnectionId(int lastConnectionId, int id, boolean inServer) {
        playersByConnectionId.put(id, getPlayerByConnectionId(lastConnectionId));
        playersByConnectionId.get(id).setConnectionId(id);
        if (inServer) {
            for (Player player : players) {
                if (player.getConnectionId() != id) {
                    MainServer.send(player.getConnectionId(), "changePlayerConnectionId",
                                    List.of(lastConnectionId, id));
                }
            }
        }
    }

    public void removePlayer(int value) {
        Player x = playersByConnectionId.get(value);
        playersByConnectionId.remove(value);
        players.remove(x);
    }

    public void startForceTerminate() {
        forceTerminateVote = 1;
    }
    public void addForceTerminateVote() {
        forceTerminateVote++;
        if (forceTerminateVote > players.size()/2) {
            for (Player player : players) {
                MainServer.removeOnlinePlayerByConnectionId(player.getConnectionId());
                MainServer.send(player.getConnectionId(),"terminateGame","");
            }
            MainServer.terminateGameById(id);
        }
    }
}
