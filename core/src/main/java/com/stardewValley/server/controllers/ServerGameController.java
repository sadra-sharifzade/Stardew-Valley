package com.stardewValley.server.controllers;

import com.esotericsoftware.kryonet.Connection;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.*;
import com.stardewValley.models.commands.SimpleList;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.Tree;
import com.stardewValley.server.MainServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class ServerGameController {
    public static void startGame(int connectionId) {
        HashMap<Integer, Player> playersByConnectionId = new HashMap<>();
        Lobby lobby = MainServer.getUserById(MainServer.getUserIdByConnectionId(connectionId)).getCurrentLobby();
        playersByConnectionId.put(connectionId, new Player(MainServer.getUserById(lobby.getAdminId()), connectionId));
        ArrayList<Integer> cons = new ArrayList<>();
        for (int i : lobby.getPlayerIds()) {
            cons.add(MainServer.getConnectionByUserId(i).getID());
            playersByConnectionId.put(MainServer.getConnectionByUserId(i).getID(), new Player(MainServer.getUserById(i),
                                                                                              MainServer.getConnectionByUserId(
                                                                                                  i).getID()));
            MainServer.send(MainServer.getConnectionByUserId(i), "chooseMap", "");
        }
        MainServer.addPlayerConnection(connectionId, new Game(playersByConnectionId));
        Game game = MainServer.getGameByConnectionId(connectionId);
        MainServer.addGameById(game.getId(), game);
        for (Integer i : cons) {
            MainServer.addPlayerConnection(i, game);
        }
        for (Player player : game.getPlayers()) {
            player.setCurrentGameId(game.getId());
            for (Player player1 : game.getPlayers()) {
                player1.getFriendshipWithOtherUsers().put(player, 0);
                player1.getTalkHistory().put(player, "");
                player1.getReceivedGifts().put(player, new ArrayList<>());
                player1.getGaveGifts().put(player, new ArrayList<>());
                player1.getTradesHistory().put(player, new ArrayList<>());
                player1.getActiveTrades().put(player, new ArrayList<>());
                if(!player.getUsername().equals(player1.getUsername()))player1.getChats().put(player.getUsername(),"");
            }
            for (NPC npc: NPC.values()){
                player.getNpcFriendships().put(npc.getName(), 0);
            }
        }

    }

    public static void selectFarm(int connId, int mapIndex) {
        Game game = MainServer.getGameByConnectionId(connId);
        game.getRemainingConnectionsToChooseMap().remove(connId);
        Player player = game.getPlayerByConnectionId(connId);
        ArrayList<Player> playerList = game.getPlayers();
        int i = playerList.indexOf(player);
        player.setFarm(switch (mapIndex + 1) {
            case 1 -> Farm.getInstance1();
            case 2 -> Farm.getInstance2();
            case 3 -> Farm.getInstance3();
            case 4 -> Farm.getInstance4();
            default -> null;
        });
        player.getFarm().setPosition((i % 2) * 70, (i / 2) * 75);
        game.getGameMap().addFarm(player.getFarm());
        int xx = (i % 2) * 70;
        int yy = (i / 2) * 75;
        for (int f = 0; f < 30; f++) {
            game.getGameMap().setGameObject(xx + f, yy, "fence");
            game.getGameMap().setGameObject(xx + f, yy + 24, "fence");
        }
        for (int f = 0; f < 25; f++) {
            game.getGameMap().setGameObject(xx, yy + f, "fence");
            game.getGameMap().setGameObject(xx + 29, yy + f, "fence");
        }
        if (game.getRemainingConnectionsToChooseMap().isEmpty()) generateMap(game);
    }

    public static void generateMap(Game game) {
        var map = game.getGameMap();
        map.addBuilding(FishShop.getInstance());
        map.addBuilding(JojaMart.getInstance());
        map.addBuilding(PierreGeneralStore.getInstance());
        map.addBuilding(StarDropSaloon.getInstance());
        map.addBuilding(MarnieRanch.getInstance());
        map.addBuilding(CarpenterShop.getInstance());
        map.addBuilding(Blacksmith.getInstance());
        map.addBuilding(new NPCHome(35, 0, 8, 8));
        map.addBuilding(new NPCHome(0, 35, 10, 12));
        map.addBuilding(new NPCHome(43, 44, 11, 10));
        map.addBuilding(new NPCHome(89, 41, 11, 11));
        map.addBuilding(new NPCHome(43, 90, 14, 10));
        map.addArea(new Lake(46, 0, 7, 23));
        map.addArea(new Quarry(30, 96, 13, 4));
        map.addArea(new Quarry(57, 96, 13, 4));

        map.getAreas().forEach(area -> fillArea(map, area));
        map.getBuildings().forEach(building -> fillArea(map, building));
        for (Farm farm : map.getFarms()) {
            fillArea(map, farm.getHome());
            fillArea(map, farm.getGreenhouse());
            farm.getLakes().forEach(lake -> fillArea(map, lake));
            farm.getQuarries().forEach(quarry -> fillArea(map, quarry));
        }
        for (int i = 12; i < 17; i++) {
            map.setGameObject(i, 24, "empty");
            map.setGameObject(i + 70, 24, "empty");
            map.setGameObject(i, 75, "empty");
            map.setGameObject(i + 70, 75, "empty");
        }
        for (int i = 7; i < 12; i++) {
            map.setGameObject(29, i, "empty");
            map.setGameObject(29, i + 75, "empty");
            map.setGameObject(70, i, "empty");
            map.setGameObject(70, i + 75, "empty");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (Player player : game.getPlayers()) {
            while (true) {
                int rnd = random.nextInt(1, 29);
                int rnd1 = random.nextInt(1, 24);
                int userX = player.getFarm().getX() + rnd;
                int userY = player.getFarm().getY() + rnd1;
                if (map.getGround(userX, userY).equals(Ground.SOIL)) {
                    player.setX(userX);
                    player.setY(userY);
                    break;
                }
            }
        }
        for (int i = 0; i < 70; i++) {
            int random1 = random.nextInt(0, 100);
            int random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                map.getGround(random1, random2).equals(Ground.SOIL)) {
                map.setGameObject(random1, random2, "grass");
            }
            random1 = random.nextInt(0, 100);
            random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                map.getGround(random1, random2).equals(Ground.SOIL)) {
                map.setGameObject(random1, random2, "fiber");
            }
            random1 = random.nextInt(0, 100);
            random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                map.getGround(random1, random2).equals(Ground.SOIL)) {
                map.setGameObject(random1, random2, "stone");
            }
        }
        for (Farm farm : map.getFarms()) {
            int x = farm.getX();
            int y = farm.getY();
            for (int k = 0; k < 40; k++) {
                int random1 = random.nextInt(0, 30);
                int random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                    map.getGround(random1, random2).equals(Ground.SOIL)) {
                    Crop object = ObjectsRegistry.getRandomCrop(Season.SPRING);
                    game.addToUpdateByDayObjects(object);
                    map.setGameObject(x + random1, y + random2, object);
                }
                random1 = random.nextInt(0, 30);
                random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                    map.getGround(random1, random2).equals(Ground.SOIL)) {
                    map.setGameObject(x + random1, y + random2, ObjectsRegistry.getRandomForagingCrop(Season.SPRING));
                }
                random1 = random.nextInt(0, 30);
                random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                    map.getGround(random1, random2).equals(Ground.SOIL)) {
                    Tree tree = ObjectsRegistry.getRandomTree(Season.SPRING);
                    game.addToUpdateByDayObjects(tree);
                    map.setGameObject(x + random1, y + random2, tree);
                }
            }
            for (Quarry quarry : farm.getQuarries()) {
                for (int k = 0; k < quarry.getHeight() * quarry.getWidth() / 5; k++) {
                    int random1 = random.nextInt(0, quarry.getWidth());
                    int random2 = random.nextInt(0, quarry.getHeight());
                    if (map.getGameObject(quarry.getX() + random1, quarry.getY() + random2).equals("empty")) {
                        map.setGameObject(quarry.getX() + random1, quarry.getY() + random2,
                                          ObjectsRegistry.getRandomForagingMineral());
                    }
                }
            }
        }
        for (Player player : game.getPlayers()) {
            System.out.println(player.getX() + " " + player.getY());
        }
        for (int connId : game.getPlayersByConnectionId().keySet()) {
            MainServer.send(MainServer.getConnectionById(connId), "gameGenerated", new SimpleList(game, "hello"));
        }
    }

    public static void fillArea(GameMap map, Area area) {
        for (int i = 0; i < area.getWidth(); i++) {
            for (int j = 0; j < area.getHeight(); j++) {
                map.setBuilding(i + area.getX(), j + area.getY(), area);
                map.setGround(i + area.getX(), j + area.getY(), area.getDefaultGround());
            }
        }
    }


    public static void startWalk(int connectionId, int direction) {
        Game game = MainServer.getGameByConnectionId(connectionId);
        game.getPlayerByConnectionId(connectionId).startWalking(direction);
        for (int connId : game.getPlayersByConnectionId().keySet()) {
            if (connId != connectionId) {
                MainServer.send(connId, "startWalking", List.of(connectionId, direction));
            }
        }
    }

    public static void stopWalk(int connectionId,List<Float> objs) {
        Game game = MainServer.getGameByConnectionId(connectionId);
        game.getPlayerByConnectionId(connectionId).stopWalking(objs.get(0),objs.get(1));
        for (int connId : game.getPlayersByConnectionId().keySet()) {
            if (connId != connectionId) {
                MainServer.send(connId, "stopWalking", List.of((float)connectionId,objs.get(0), objs.get(1)));
            }
        }
    }

    public static void broadcastPlayerLeft(String username, Game game) {
        for (Player player : game.getPlayers()) {
            if (!player.getUsername().equals(username)) {
                MainServer.send(player.getConnectionId(),"playerLeft",username);
            }
        }
    }

    public static void voteForExit(int id, String value) {
        Game game = MainServer.getGameByConnectionId(id);
        game.startExitVote(value.split("88888")[1]);
        for (Player player: game.getPlayers()) {
            if (player.getConnectionId()!=id)
                MainServer.send(player.getConnectionId(),"voteForExit",value);
        }
    }

    public static void addPlayerVote(int id) {
        Game game = MainServer.getGameByConnectionId(id);
        game.addExitVote();
    }

    public static void startForceTerminate(int id) {
        Game game = MainServer.getGameByConnectionId(id);
        game.startForceTerminate();
        for (Player player : game.getPlayers()) {
            if (player.getConnectionId() != id) {
                MainServer.send(player.getConnectionId(),"startForceTerminate",id);
            }
        }
    }

    public static void addForceTerminateVote(int id) {
        Game game = MainServer.getGameByConnectionId(id);
        game.addForceTerminateVote();
    }

    public static void tileGroundCChanged(Connection connection, List objs) {
        Game game = MainServer.getGameByConnectionId(connection.getID());
        String groundType = objs.get(0).toString();
        int x = (int)objs.get(1);
        int y = (int)objs.get(2);
        if (groundType.equals("plowed_soil")) {
            game.getGameMap().getTile(x,y).setGround(Ground.PLOWED_SOIL);
        }
        for (int connId : game.getPlayersByConnectionId().keySet()) {
            if (connId != connection.getID()) {
                MainServer.send(connId, "tileGroundChanged", objs);
            }
        }

    }

    public static void timeChange(int id, int value) {
        Game game = MainServer.getGameByConnectionId(id);
        if (id == game.getTimerConnectionId()){
            game.getDateAndTime().nextHour2(game);
        } else if (game.getTimerConnectionId()==-1){
            game.setTimerConnectionId(id);
            game.getDateAndTime().nextHour2(game);
        }
        System.out.println(game.getDateAndTime().getTime());
    }

    public static void addToPublicChat(int id, String value) {
        Game game = MainServer.getGameByConnectionId(id);
        Player player = game.getPlayerByConnectionId(id);
        game.addToPublicChat(player.getUsername()+": "+value);
        for (int connId : game.getPlayersByConnectionId().keySet()) {
            MainServer.send(connId, "addToPublicChat", player.getUsername()+": "+value);
        }
    }

    public static void addToPrivateChat(int id, String value) {
        Game game = MainServer.getGameByConnectionId(id);
        Player player = game.getPlayerByConnectionId(id);
        String username = value.split(": ")[0];
        String message = value.split(": ")[1];
        for (Player player1 : game.getPlayers()) {
            if (player1.getUsername().equals(username)) {
                player1.addToChat(player.getUsername(),message,false);
                player.addToChat(username,message,true);
                MainServer.send(player1.getConnectionId(),"addToPrivateChat", player.getUsername()+": "+message);
            }
        }
    }
}
