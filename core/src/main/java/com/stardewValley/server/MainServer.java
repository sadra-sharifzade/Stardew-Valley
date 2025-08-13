package com.stardewValley.server;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.Area;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.commands.Command;
import com.stardewValley.models.commands.SimpleList;
import com.stardewValley.models.commands.SimpleObject;
import com.stardewValley.models.commands.clientCommands.*;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;
import com.stardewValley.models.commands.serverCommands.LoginStatus;
import com.stardewValley.models.enums.InventoryType;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;
import com.stardewValley.models.livingThing.Animal;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.tools.Inventory;
import com.stardewValley.models.tools.TrashCan;
import com.stardewValley.server.controllers.LobbyController;
import com.stardewValley.server.controllers.RegisterLoginController;
import com.stardewValley.server.controllers.ServerGameController;
import org.apache.fury.Fury;
import org.apache.fury.config.Language;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;

public class MainServer {
    private Server server;
    private static MainServer instance;
    private ConcurrentHashMap<Integer, Game> activeGamesById = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, Game> activeGamesByPlayerConnectionId = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, User> onlineUsersByConnectionId = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, User> onlineUsersById = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, Integer> onlineUserIdsByConnectionId = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Lobby> activeLobbiesById = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, String> playerCurrentLobbyIdByUserId = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer,Game> waitingGamesById = new ConcurrentHashMap<>();
    ConcurrentHashMap<Integer, ScheduledFuture<?>> disconnectTasks = new ConcurrentHashMap<>();
    ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private static Fury fury = Fury.builder().withLanguage(Language.JAVA)
        .requireClassRegistration(false).withRefTracking(true)
        .build();

    public static void removeOnlinePlayerByConnectionId(int connectionId) {
        instance.activeGamesByPlayerConnectionId.remove(connectionId);
    }

    public static void terminateGameById(int gameId) {
        saveGame(instance.activeGamesById.remove(gameId));
    }

    public static void addUser(final User user, final int connId) {
        instance.onlineUsersByConnectionId.put(connId, user);
        instance.onlineUsersById.put(user.getId(), user);
        instance.onlineUserIdsByConnectionId.put(connId, user.getId());
        sendUpdatedPlayers();
    }

    public static void addPlayerConnection(final int connId, Game game) {
        instance.activeGamesByPlayerConnectionId.put(connId, game);
    }

    public static Game getGameByConnectionId(final int connId) {
        return instance.activeGamesByPlayerConnectionId.get(connId);
    }

    public static void addGameById(final int gameId, final Game game) {
        instance.activeGamesById.put(gameId, game);
    }

    public static Game getGameById(final int gameId) {
        return instance.activeGamesById.get(gameId);
    }

    public static ConcurrentHashMap<String, Lobby> getActiveLobbiesById() {return instance.activeLobbiesById;}

    public static Lobby getLobby(final String lobbyId) {return instance.activeLobbiesById.get(lobbyId);}

    public static Connection getConnectionByUserId(final int userId) {
        for (Map.Entry<Integer, Integer> entry : instance.onlineUserIdsByConnectionId.entrySet()) {
            if (entry.getValue() == userId) return getConnectionById(entry.getKey());
        }
        return null;
    }

    public static Connection getConnectionById(final int connectionId) {
        for (Connection connection : instance.server.getConnections()) {
            if (connectionId == connection.getID()) return connection;
        }
        return null;
    }

    public static int getUserIdByConnectionId(
        final int connId) {return instance.onlineUserIdsByConnectionId.getOrDefault(connId, 0);}

    public static void addLobby(final Lobby lobby) {
        instance.activeLobbiesById.put(lobby.getId(), lobby);
    }

    public static void removeLobby(final Lobby lobby) {
        send(getConnectionByUserId(lobby.getAdminId()), "leaveLobby", "");
        for (int id : lobby.getPlayerIds()) {
            send(getConnectionByUserId(id), "leaveLobby", "");
        }
        instance.activeLobbiesById.remove(lobby.getId());

    }
    public static void justRemoveLobby(final Lobby lobby) {
        instance.activeLobbiesById.remove(lobby.getId());
    }

    public static void joinLobby(Integer userId, String lobbyId) {
        instance.playerCurrentLobbyIdByUserId.put(userId, lobbyId);
        Lobby lobby = instance.activeLobbiesById.get(lobbyId);
        instance.onlineUsersById.get(userId).setCurrentLobby(lobby);
        if (lobby.getAdminId() != userId) lobby.addPlayerId(userId);
        sendUpdatedLobby(lobby.getAdminId());
        for (int i : lobby.getPlayerIds()) {
            sendUpdatedLobby(i);
        }
        sendUpdatedPlayers();
        lobby.setJoined(true);
    }

    public static void sendUpdatedLobby(int userId) {
        send(getConnectionByUserId(userId), "updateLobby", new LobbyWrapper(getUserById(userId).getCurrentLobby()));
    }

    public static User getUserById(int id) {
        return instance.onlineUsersById.get(id);
    }

    public static void sendUpdatedPlayers() {
        List<String> playersAndCurrentLobbies = new ArrayList<>();
        for (User u : instance.onlineUsersByConnectionId.values()) {
            playersAndCurrentLobbies.add(u.getUsername());
            playersAndCurrentLobbies.add(u.getCurrentLobby().getNickName());
        }
        for (Connection c : instance.server.getConnections()) {
            c.sendTCP(new SimpleList(playersAndCurrentLobbies, "updateOnlinePlayers"));
        }
    }

    public static void removeUser(final int connId) {
        instance.onlineUsersByConnectionId.remove(connId);
        instance.onlineUsersById.remove(instance.onlineUserIdsByConnectionId.get(connId));
        instance.onlineUserIdsByConnectionId.remove(connId);
        sendUpdatedPlayers();
    }

    public static void saveGame(final Game game) {
        byte[] data = fury.serialize(game);
        for (Player player : game.getPlayers()) {
            User user = getUserById(player.getUserID());
            if(!user.getGameIds().contains(game.getId()))user.addGameId(game.getId());
            DBHelper.updateUser(user);
        }

        try (FileOutputStream stream = new FileOutputStream("gamesData/" + game.getId() + ".ser")) {
            stream.write(data);
            System.out.println("Saved Game " + game.getId() );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Game loadGame(final int id) {
        try {
            byte[] data = Files.readAllBytes(Paths.get("./gamesData/" + id + ".ser"));
            Game game = (Game) fury.deserialize(data);
            instance.waitingGamesById.put(id, game);
            return game;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public MainServer(String[] args) throws IOException {
        server = new Server(64 * 10 * 1024, 20 * 1024 * 1024);
        instance = this;
        ObjectsRegistry.loadObjects();
        DBHelper.initializeDatabase();
        registerClasses(server.getKryo());
        server.addListener(new Listener() {
            public void received(Connection connection, Object object) {
                handleCommand(connection, object);
            }

            public void connected(Connection connection) {
                System.out.println(connection.getRemoteAddressTCP() + " " + connection.getID());
            }

            public void disconnected(Connection connection) {
                int connectionId = connection.getID();

                ScheduledFuture<?> task = scheduler.schedule(() -> {
                    Game game = getGameByConnectionId(connectionId);
                    Player player = game.getPlayerByConnectionId(connectionId);
                    saveGame(game);
                    ServerGameController.broadcastPlayerLeft(player.getUsername(), game);
                    removeUser(connectionId);
                    instance.activeGamesById.remove(game.getId());
                    for (Player p : game.getPlayers()) {
                        instance.activeGamesByPlayerConnectionId.remove(p.getConnectionId());
                    }

                    disconnectTasks.remove(player.getUsername());
                    System.out.println("Player " + player.getUsername() + " removed after 2 minutes.");
                }, 10, TimeUnit.SECONDS);

                disconnectTasks.put(getUserIdByConnectionId(connectionId), task);
            }
        });

        server.bind(54555, 54777);
        server.start();
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(300000);
                    for (Lobby lobby : instance.activeLobbiesById.values()) {
                        if (!lobby.isJoined()) MainServer.removeLobby(lobby);
                        else lobby.setJoined(false);
                    }
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }

        }).start();
    }

    private void handleCommand(Connection connection, Object object) {
        if (object instanceof SimpleObject) {
            SimpleObject simpleObject = (SimpleObject) object;
            if (simpleObject.requestType.equals("checkUsernameUnique")) {
                send(connection, "isUsernameUnique",
                     RegisterLoginController.checkUsernameUnique((String) simpleObject.value));
            } else if (simpleObject.requestType.equals("getUserSecurityQuestion")) {
                User user = DBHelper.getUserByUsername((String) simpleObject.value);
                if (user != null) send(connection, "userSecurityQuestionIndex", user.getQuestion().getKey());
                else send(connection, "userSecurityQuestionIndex", -1);
            } else if (simpleObject.requestType.equals("defaultLogin")) {
                send(connection, "loginNow",
                     RegisterLoginController.checkToken((String) simpleObject.value, connection));
            } else if (simpleObject.requestType.equals("logout")) {
                removeUser(connection.getID());
            } else if (simpleObject.requestType.equals("leaveLobby")) {
                LobbyController.leaveLobby(connection);
            } else if (simpleObject.requestType.equals("joinLobby")) {
                LobbyController.joinLobby(connection, (String) simpleObject.value);
            } else if (simpleObject.requestType.equals("getAllLobbies")) {
                sendNormal(connection, "allLobbiesInfo", LobbyController.getAllLobbiesInfo());
            } else if (simpleObject.requestType.equals("startGame")) {
                ServerGameController.startGame(connection.getID());
            } else if (simpleObject.requestType.equals("mapChoose")) {
                ServerGameController.selectFarm(connection.getID(), (int) simpleObject.value);
            } else if (simpleObject.requestType.equals("startWalking")) {
                ServerGameController.startWalk(connection.getID(), (int) simpleObject.value);
            } else if (simpleObject.requestType.equals("reconnect")) {
                int userId = (int) simpleObject.value;
                int lastConnectionId = 0;
                for (int i : instance.onlineUserIdsByConnectionId.keySet()) {
                    if (instance.onlineUserIdsByConnectionId.get(i) == userId) {
                        lastConnectionId = i;
                        break;
                    }
                }
                instance.onlineUserIdsByConnectionId.put(connection.getID(),
                                                         instance.onlineUserIdsByConnectionId.remove(lastConnectionId));
                instance.onlineUsersById.put(userId, instance.onlineUsersByConnectionId.remove(lastConnectionId));
                instance.onlineUsersByConnectionId.put(connection.getID(), instance.onlineUsersById.get(userId));
                instance.activeGamesByPlayerConnectionId.put(connection.getID(),
                                                             instance.activeGamesByPlayerConnectionId.remove(lastConnectionId));
                instance.activeGamesByPlayerConnectionId.get(connection.getID()).changePlayerConnectionId(lastConnectionId,
                                                                                                 connection.getID(),
                                                                                                 true);
                send(connection, "gameGenerated",
                     new SimpleList(instance.activeGamesByPlayerConnectionId.get(connection.getID()), "hello"));
            } else if (simpleObject.requestType.equals("startVote")) {
                ServerGameController.voteForExit(connection.getID(), (String) simpleObject.value);
            } else if (simpleObject.requestType.equals("addPlayerVote")) {
                ServerGameController.addPlayerVote(connection.getID());
            } else if (simpleObject.requestType.equals("startForceTerminate")) {
                ServerGameController.startForceTerminate(connection.getID());
            } else if (simpleObject.requestType.equals("addForceTerminateVote")) {
                ServerGameController.addForceTerminateVote(connection.getID());
            } else if (simpleObject.requestType.equals("changeTime")) {
                ServerGameController.timeChange(connection.getID(), (int) simpleObject.value);
            } else if (simpleObject.requestType.equals("publicChat")) {
                ServerGameController.addToPublicChat(connection.getID(), (String) simpleObject.value);
            } else if (simpleObject.requestType.equals("privateChat")) {
                ServerGameController.addToPrivateChat(connection.getID(), (String) simpleObject.value);
            } else if (simpleObject.requestType.equals("updateUser")) {
                RegisterLoginController.updateUser((User) simpleObject.value, connection);
            } else if (simpleObject.requestType.equals("dayEnded")) {
                ServerGameController.dayEnded(connection.getID(), (int) simpleObject.value);
            } else if (simpleObject.requestType.equals("startSavedGame")) {
                int gameId = (int) simpleObject.value;
                Game game = instance.waitingGamesById.get(gameId);
                if (game==null) game = loadGame(gameId);
                if (game.playerLoaded(getUserIdByConnectionId(connection.getID()),connection.getID())){
                    instance.waitingGamesById.remove(gameId);
                    instance.activeGamesById.put(gameId,game);
                    for (int i: game.getPlayersByConnectionId().keySet()) {
                        instance.activeGamesByPlayerConnectionId.put(i,game);
                        send(i,"gameGenerated",new SimpleList(game,""));
                    }
                }
            } else if (simpleObject.requestType.equals("getSavedGames")) {
                send(connection,"savedGames",getUserById(getUserIdByConnectionId(connection.getID())).getGameIdsString());
            } else if (simpleObject.requestType.equals("updateMoney")) {
                ServerGameController.updateMoney(connection.getID(), (int) simpleObject.value);
            }
        } else if (object instanceof SimpleList simpleList) {
            List objs = (List) simpleList.deserialize();
            if (simpleList.requestType.equals("forgetPassword")) {
                send(connection, "securityQuestionCheck",
                     RegisterLoginController.checkSecurityQuestion((String) objs.get(0), (String) objs.get(1)));
            } else if (simpleList.requestType.equals("changePassword")) {
                RegisterLoginController.changePassword((String) objs.get(0), (String) objs.get(1));
            } else if (simpleList.requestType.equals("login")) {
                send(connection, "loginStatus",
                     RegisterLoginController.login((String) objs.get(0), (String) objs.get(1), connection));
            } else if (simpleList.requestType.equals("createLobby")) {
                LobbyController.createLobby(connection, (List<String>) objs);
            } else if (simpleList.requestType.equals("stopWalking")) {
                ServerGameController.stopWalk(connection.getID(), (List<Float>) objs);
            } else if (simpleList.requestType.equals("reconnect")) {
            } else if (simpleList.requestType.equals("sendGift")) {
                ServerGameController.handleSendGift(
                    connection.getID(),
                    (String) objs.get(0),  // receiver username
                    (String) objs.get(1),  // item name
                    (int) objs.get(2)      // amount
                );
            } else if (simpleList.requestType.equals("updateInventory")) {
                Game game = MainServer.getGameByConnectionId(connection.getID());
                Player player = game.getPlayerByConnectionId(connection.getID());
                String itemName = (String) objs.get(0);
                int delta = (int) objs.get(1);
                Inventory inv = player.getInventory();
                if (delta > 0) {
                    inv.addToInventory(itemName, delta);
                } else {
                    inv.removeFromInventory(itemName, -delta);
                }
            } else if (simpleList.requestType.equals("setGameObject")) {
                ServerGameController.setGameObject(connection.getID(), (GameObject) objs.get(2), (int) objs.get(0),
                                                   (int) objs.get(1));
            } else if (simpleList.requestType.equals("addToUpdateByDayObjects")) {
                ServerGameController.addToUpdate(connection.getID(), true, (int) objs.get(0), (int) objs.get(1));
            } else if (simpleList.requestType.equals("addToUpdateByTimeObjects")) {
                ServerGameController.addToUpdate(connection.getID(), false, (int) objs.get(0), (int) objs.get(1));
            } else if (simpleList.requestType.equals("tileGroundChanged")) {
                ServerGameController.tileGroundCChanged(connection, objs);
            } else if (simpleList.requestType.equals("watered")) {
                ServerGameController.watered(connection.getID(), (int) objs.get(0), (int) objs.get(1));
            } else if (simpleList.requestType.equals("questDone")) {
                ServerGameController.questDone(connection.getID(),(String) objs.get(0),(String) objs.get(1));
            } else if (simpleList.requestType.equals("updateShop")) {
                ServerGameController.updateShop(connection.getID(), (String) objs.get(0), (String) objs.get(1), (int) objs.get(2));
            }
        } else if (object instanceof RegisterUser) {
            send(connection, "userIdAfterRegister",
                 RegisterLoginController.registerUser((RegisterUser) object, connection));
        } else if (object instanceof TalkMessage talkMessage) {
            ServerGameController.handleTalkMessage(connection, talkMessage);
        } else if (object instanceof SendGiftMessage) {
            SendGiftMessage msg = (SendGiftMessage) object;
            ServerGameController.handleSendGift(
                connection.getID(),
                msg.getReceiverUsername(),
                msg.getItemName(),
                msg.getAmount()
            );
        } else if (object instanceof RateGiftMessage) {
            ServerGameController.handleRateGift(
                connection.getID(),
                (RateGiftMessage) object
            );
        } else if (object instanceof RequestGiftHistory) {
            ServerGameController.handleGiftHistoryRequest(
                connection.getID(),
                (RequestGiftHistory) object
            );
        } else if (object instanceof HugMessage) {
            ServerGameController.handleHug(connection.getID(), (HugMessage) object);
        } else if (object instanceof BuyFlowerMessage) {
            ServerGameController.handleBuyFlower(connection.getID(), (BuyFlowerMessage) object);
        } else if (object instanceof AskMarriageMessage) {
            ServerGameController.handleAskMarriage(connection.getID(), (AskMarriageMessage) object);
        } else if (object instanceof RespondMarriageMessage) {
            ServerGameController.handleRespondMarriage(connection.getID(), (RespondMarriageMessage) object);
        }


    }

    private void registerClasses(com.esotericsoftware.kryo.Kryo kryo) {
        kryo.register(User.class);
        kryo.register(SimpleObject.class);
        kryo.register(RegisterUser.class);
        kryo.register(LoginStatus.class);
        kryo.register(SimpleList.class);
        kryo.register(byte[].class);
        kryo.register(Result.class);
        kryo.register(LobbyWrapper.class);
        kryo.register(List.class);
        kryo.register(ArrayList.class);
        kryo.register(HashMap.class);
        kryo.register(HashSet.class);
        kryo.register(Game.class);
        kryo.register(Player.class);
        kryo.register(GameMap.class);
        kryo.register(DateAndTime.class);
        kryo.register(Weather.class);
        kryo.register(Tile.class);
        kryo.register(Area.class);
        kryo.register(Building.class);
        kryo.register(Farm.class);
        kryo.register(GameObject.class);
        kryo.register(Ground.class);
        kryo.register(InventoryType.class);
        kryo.register(Inventory.class);
        kryo.register(Animal.class);
        kryo.register(TrashCan.class);
        kryo.register(Trade.class);
        kryo.register(NPC.class);
        kryo.register(Recipe.class);
        kryo.register(Gift.class);
        kryo.register(Season.class);
        kryo.register(DateAndTime.DayOfWeek.class);
        kryo.register(Tile[][].class);
        kryo.register(Tile[].class);
        kryo.register(com.stardewValley.models.commands.clientCommands.TalkMessage.class);
        kryo.register(SendGiftMessage.class);
        kryo.register(RateGiftMessage.class);
        kryo.register(RequestGiftHistory.class);
        kryo.register(Gift.class);
        kryo.register(AskMarriageMessage.class);
        kryo.register(BuyFlowerMessage.class);
        kryo.register(HugMessage.class);
        kryo.register(RespondMarriageMessage.class);

    }

    public static void main(String[] args) throws IOException {
        new MainServer(args);
    }

    public static void send(Connection connection, Command command) {connection.sendTCP(command);}

    public static void send(Connection connection, String requestType, Object object) {
        try {
            if (object instanceof List) {
                connection.sendTCP(new SimpleList(object, requestType));
            } else connection.sendTCP(new SimpleObject(requestType, object));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void send(int connectionId, String requestType, Object object) {
        try {
            Connection connection = getConnectionById(connectionId);
            if (object instanceof List) {
                connection.sendTCP(new SimpleList(object, requestType));
            } else connection.sendTCP(new SimpleObject(requestType, object));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void sendNormal(Connection connection, String requestType, Object object) {
        connection.sendTCP(new SimpleObject(requestType, object));
    }


}
