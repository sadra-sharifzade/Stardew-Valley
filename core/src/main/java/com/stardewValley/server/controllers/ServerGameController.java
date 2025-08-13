package com.stardewValley.server.controllers;

import com.esotericsoftware.kryonet.Connection;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.*;
import com.stardewValley.models.commands.SimpleList;
import com.stardewValley.models.commands.clientCommands.*;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.Tree;
import com.stardewValley.server.MainServer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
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
        MainServer.justRemoveLobby(lobby);
        MainServer.sendUpdatedPlayers();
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
            while (true) {
                int rnd = random.nextInt(1, 29);
                int rnd1 = random.nextInt(1, 24);
                int shippingBinX = player.getFarm().getX() + rnd;
                int shippingBinY = player.getFarm().getY() + rnd1;
                if (map.getGround(shippingBinX, shippingBinY).equals(Ground.SOIL)) {
                    player.getFarm().setShippingBin(new ShippingBin(player));
                    map.setGameObject(shippingBinX, shippingBinY,player.getFarm().getShippingBin());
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
        } else if (groundType.equals("soil")){
            game.getGameMap().getTile(x,y).setGround(Ground.SOIL);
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
            game.getDateAndTime().nextHourServer(game);
        } else if (game.getTimerConnectionId()==-1){
            game.setTimerConnectionId(id);
            game.getDateAndTime().nextHourServer(game);
        }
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

    public static void handleTalkMessage(Connection connection, TalkMessage talkMessage) {

        int senderConnId = connection.getID();
        Game senderGame = MainServer.getGameByConnectionId(senderConnId);

        Player sender = senderGame.getPlayerByConnectionId(senderConnId);
        Player receiver = null;

        for (Player p : senderGame.getPlayers()) {
            if (p.getUsername().equals(talkMessage.toUsername)) {
                receiver = p;
                break;
            }
        }

        if (receiver == null || receiver.equals(sender)) return;

        if (!sender.isNearby(receiver)) {
            MainServer.send(connection, "talkResult", "You are not near " + receiver.getUsername());
            return;
        }

        sender.getFriendshipWithOtherUsers().merge(receiver, 20, Integer::sum);
        receiver.getFriendshipWithOtherUsers().merge(sender, 20, Integer::sum);
        MainServer.send(sender.getConnectionId(), "addFriendships",List.of(sender.getUsername(),receiver.getUsername(), 20));
        MainServer.send(receiver.getConnectionId(), "addFriendships",List.of(receiver.getUsername(),sender.getUsername(), 20));


        sender.getTalkHistory().merge(receiver, "You: " + talkMessage.message + "\n", String::concat);
        receiver.getTalkHistory().merge(sender, sender.getUsername() + ": " + talkMessage.message + "\n", String::concat);

        receiver.setHasMessage(true);

        if (receiver.equals(sender.getSpouse())) {
            receiver.increaseEnergy(50);
            sender.increaseEnergy(50);
        }

        MainServer.send(connection, "talkResult", "Message sent to " + receiver.getUsername());

        MainServer.send(receiver.getConnectionId(), "incomingTalk", sender.getUsername() + ": " + talkMessage.message);
    }


    public static void handleSendGift(int connectionId, String receiverUsername, String itemName, int amount) {
        try {
            Game game = MainServer.getGameByConnectionId(connectionId);
            Player sender = game.getPlayerByConnectionId(connectionId);
            Player receiver=null;
            for (Player p : game.getPlayers()) {
                if (p.getUsername().equals(receiverUsername)) {
                    receiver = p;
                    break;
                }
            }

            if (sender == null || receiver == null) {
                MainServer.send(connectionId, "giftError", "Player not found");
                return;
            }

            if (!sender.isNearby(receiver)) {
                MainServer.send(connectionId, "giftError", "You must be near the player to send a gift");
                return;
            }

            if (!sender.getInventory().hasItem(itemName, amount)) {
                MainServer.send(connectionId, "giftError", "You don't have enough items");
                return;
            }

            sender.getInventory().removeFromInventory(itemName, amount);
            receiver.getInventory().addToInventory(itemName, amount);

            MainServer.send(sender.getConnectionId(), "updateInventory", List.of(itemName, -amount));
            MainServer.send(receiver.getConnectionId(), "updateInventory", List.of(itemName, amount));



            Gift gift = new Gift(itemName, amount);
            sender.getGaveGifts().computeIfAbsent(receiver, k -> new ArrayList<>()).add(gift);
            receiver.getReceivedGifts().computeIfAbsent(sender, k -> new ArrayList<>()).add(gift);


            MainServer.send(connectionId, "giftSent", "Gift sent successfully");
            MainServer.send(receiver.getConnectionId(), "newGiftNotification",
                sender.getUsername() + " sent you " + amount + " " + itemName);

        } catch (Exception e) {
            MainServer.send(connectionId, "giftError", "Error processing gift: " + e.getMessage());
        }
    }

    public static void handleRateGift(int connectionId, RateGiftMessage message) {
        try {
            Game game = MainServer.getGameByConnectionId(connectionId);
            Player player = game.getPlayerByConnectionId(connectionId);

            for (Map.Entry<Player, ArrayList<Gift>> entry : player.getReceivedGifts().entrySet()) {
                for (Gift gift : entry.getValue()) {
                    if (gift.getId() == message.getGiftId()) {
                        gift.setRate(message.getRate());

                        int friendshipChange = (int)(message.getRate() - 3) * 30 + 15;
                        Player giver = entry.getKey();

                        player.getFriendshipWithOtherUsers().merge(giver, friendshipChange, Integer::sum);
                        giver.getFriendshipWithOtherUsers().merge(player, friendshipChange, Integer::sum);

                        MainServer.send(player.getConnectionId(), "addFriendships",List.of(player.getUsername(),giver.getUsername(), friendshipChange));
                        MainServer.send(giver.getConnectionId(), "addFriendships",List.of(giver.getUsername(),player.getUsername(), friendshipChange));

                        MainServer.send(connectionId, "giftRated", "Thank you for rating the gift!");
                        return;
                    }
                }
            }

            MainServer.send(connectionId, "giftError", "Gift not found");
        } catch (Exception e) {
            MainServer.send(connectionId, "giftError", "Error rating gift: " + e.getMessage());
        }
    }

    public static void handleGiftHistoryRequest(int connectionId, RequestGiftHistory message) {
        try {
            Game game = MainServer.getGameByConnectionId(connectionId);
            Player player = game.getPlayerByConnectionId(connectionId);
            Player target =null;
            for (Player p : game.getPlayers()) {
                if (p.getUsername().equals(message.getUsername())) {
                    target = p;
                    break;
                }
            }

            if (target == null) {
                MainServer.send(connectionId, "giftError", "Player not found");
                return;
            }

            List<Gift> sentGifts = player.getGaveGifts().getOrDefault(target, new ArrayList<>());
            List<Gift> receivedGifts = player.getReceivedGifts().getOrDefault(target, new ArrayList<>());

            MainServer.send(connectionId, "giftHistory", List.of(sentGifts, receivedGifts));
        } catch (Exception e) {
            MainServer.send(connectionId, "giftError", "Error retrieving gift history: " + e.getMessage());
        }
    }

    public static void handleHug(int connId, HugMessage msg) {
        Game game = MainServer.getGameByConnectionId(connId);
        Player sender = game.getPlayerByConnectionId(connId);
        Player receiver =null;
        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(msg.getTargetUsername())) {
                receiver = p;
                break;
            }
        }
        if (receiver == null) {
            MainServer.send(connId, "error", "Target user not found.");
            return;
        }
        if (sender.equals(receiver)) {
            MainServer.send(connId, "error", "You can't hug yourself.");
            return;
        }
        if (!sender.isNearby(receiver)) {
            MainServer.send(connId, "error", "You must be near the player to hug.");
            return;
        }
        int xp = sender.getFriendshipWithOtherUsers().getOrDefault(receiver, 0);
        if (getLevelByXp(xp) < 2) {
            MainServer.send(connId, "error", "You must reach friendship level2 to hug.");
            return;
        }
        sender.getFriendshipWithOtherUsers().merge(receiver, 60, Integer::sum);
        receiver.getFriendshipWithOtherUsers().merge(sender, 60, Integer::sum);

        MainServer.send(sender.getConnectionId(), "addFriendships",List.of(sender.getUsername(),receiver.getUsername(), 60));
        MainServer.send(receiver.getConnectionId(), "addFriendships",List.of(receiver.getUsername(),sender.getUsername(), 60));



        MainServer.send(connId, "hugSuccess", "You hugged " + receiver.getUsername());
        MainServer.send(receiver.getConnectionId(), "newHugNotification",
            sender.getUsername() + " hugged you!");
    }

    public static void handleBuyFlower(int connId, BuyFlowerMessage msg) {
        Game game = MainServer.getGameByConnectionId(connId);
        Player sender = game.getPlayerByConnectionId(connId);
        Player receiver =null;
        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(msg.getTargetUsername())) {
                receiver = p;
                break;
            }
        }        if (receiver == null) {
            MainServer.send(connId, "error", "Target user not found.");
            return;
        }
        if (sender.equals(receiver)) {
            MainServer.send(connId, "error", "You can't give flower to yourself.");
            return;
        }
        if (!sender.isNearby(receiver)) {
            MainServer.send(connId, "error", "You must be near the player to send a flower.");
            return;
        }
        if (!sender.getInventory().hasItem("flower", 1)) {
            MainServer.send(connId, "error", "You don't have a flower to send.");
            return;
        }
        if (!receiver.getInventory().addToInventory("flower", 1)) {
            MainServer.send(connId, "error", "Receiver's inventory is full.");
            return;
        }
        sender.getInventory().removeFromInventory("flower", 1);
        MainServer.send(sender.getConnectionId(), "updateInventory", List.of("flower", -1));
        MainServer.send(receiver.getConnectionId(), "updateInventory", List.of("flower", 1));



        receiver.setHasFlower(true);
        sender.getFriendshipWithOtherUsers().merge(receiver, 30, Integer::sum);
        receiver.getFriendshipWithOtherUsers().merge(sender, 30, Integer::sum);

        MainServer.send(sender.getConnectionId(), "addFriendships",List.of(sender.getUsername(),receiver.getUsername(), 30));
        MainServer.send(receiver.getConnectionId(), "addFriendships",List.of(receiver.getUsername(),sender.getUsername(), 30));

        MainServer.send(connId, "flowerSent", "Flower sent to " + receiver.getUsername());
        MainServer.send(receiver.getConnectionId(), "newFlowerNotification",
            sender.getUsername() + " gave you a flower!");
    }

    public static void handleAskMarriage(int connId, AskMarriageMessage msg) {
        Game game = MainServer.getGameByConnectionId(connId);
        Player sender = game.getPlayerByConnectionId(connId);
        Player receiver =null;
        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(msg.getTargetUsername())) {
                receiver = p;
                break;
            }
        }
        if (receiver == null) {
            MainServer.send(connId, "error", "Target user not found.");
            return;
        }
        if (sender.equals(receiver)) {
            MainServer.send(connId, "error", "You can't marry yourself.");
            return;
        }
        int xp = sender.getFriendshipWithOtherUsers().getOrDefault(receiver, 0);
        if (getLevelByXp(xp) < 3) {
            MainServer.send(connId, "error", "Friendship level must be ≥3 to propose marriage.");
            return;
        }
        if (!sender.isNearby(receiver)) {
            MainServer.send(connId, "error", "You must be near the user to propose marriage.");
            return;
        }
        if (!sender.getInventory().hasItem(msg.getRingName(), 1)) {
            MainServer.send(connId, "error", "You don't have the ring '" + msg.getRingName() + "'.");
            return;
        }
        if (!sender.isMale() || sender.isMale() == receiver.isMale()) {
            MainServer.send(connId, "error", "Marriage allowed only between opposite genders.");
            return;
        }
        sender.setPendingMarriageRequest(receiver, msg.getRingName());
        MainServer.send(connId, "marriageRequested",
            "Marriage request sent to " + receiver.getUsername());
        MainServer.send(receiver.getConnectionId(), "marriageRequestNotification",
            sender.getUsername() + " proposed with ring " + msg.getRingName());
    }

    public static void handleRespondMarriage(int connId, RespondMarriageMessage msg) {
        Game game = MainServer.getGameByConnectionId(connId);
        Player receiver = game.getPlayerByConnectionId(connId);
        Player sender =null;
        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(msg.getSenderUsername())) {
                sender = p;
                break;
            }
        }
        if (sender == null) {
            MainServer.send(connId, "error", "Sender user not found.");
            return;
        }
        String ring = receiver.getPendingMarriageRequest(sender);
        if (ring == null) {
            MainServer.send(connId, "error", "No pending marriage request from this user.");
            return;
        }
        if (msg.isAccepted()) {
            if (!sender.getInventory().hasItem(ring, 1)) {
                MainServer.send(connId, "error", "Sender no longer has the ring.");
                return;
            }
            sender.getInventory().removeFromInventory(ring,1);
            sender.getInventory().addToInventory(ring,1);
            MainServer.send(sender.getConnectionId(), "updateInventory", List.of(ring, -1));
            MainServer.send(receiver.getConnectionId(), "updateInventory", List.of(ring, 1));


            receiver.setSpouse(sender);
            sender.setSpouse(receiver);
            sender.getFriendshipWithOtherUsers().put(receiver, 1000);
            receiver.getFriendshipWithOtherUsers().put(sender, 1000);

            MainServer.send(sender.getConnectionId(), "addFriendships",List.of(sender.getUsername(),receiver.getUsername(), 1000));
            MainServer.send(receiver.getConnectionId(), "addFriendships",List.of(receiver.getUsername(),sender.getUsername(), 1000));


            MainServer.send(receiver.getConnectionId(), "marriageAccepted",
                "You married " + sender.getUsername());
            MainServer.send(sender.getConnectionId(), "marriageAccepted",
                receiver.getUsername() + " accepted your proposal!");
        } else {
            sender.getFriendshipWithOtherUsers().put(receiver, 0);
            receiver.getFriendshipWithOtherUsers().put(sender, 0);

            MainServer.send(sender.getConnectionId(), "addFriendships",List.of(sender.getUsername(),receiver.getUsername(), -1000));
            MainServer.send(receiver.getConnectionId(), "addFriendships",List.of(receiver.getUsername(),sender.getUsername(), -1000));

            MainServer.send(receiver.getConnectionId(), "marriageRejected",
                "You rejected the proposal from " + sender.getUsername());
            MainServer.send(sender.getConnectionId(), "marriageRejected",
                receiver.getUsername() + " rejected your proposal.");
        }
    }


    public static void dayEnded(int id, int value) {
        new Thread(new Runnable() {
            public void run() {
                Game game = MainServer.getGameByConnectionId(id);
                ConcurrentHashMap<Player,Integer> isInHome = game.getIsHomeInNight();
                isInHome.put(game.getPlayerByConnectionId(id),value);
                int tries = 0;
                while (isInHome.containsValue(0) && tries < 1000000) {
                    tries++;
                }
                if (isInHome.containsValue(2)) {
                    MainServer.send(id, "dayEnd", "wait");
                } else{
                    MainServer.send(id, "dayEnd", "smth");
                    if(id==game.getTimerConnectionId()){
                        game.getDateAndTime().nextDay(game);
                        for (Player p : game.getPlayers()) {
                            MainServer.send(p.getConnectionId(), "map", new SimpleList(game.getGameMap(),"map"));
                            MainServer.send(p.getConnectionId(),"tomorrowWeather",game.getNextDayWeather());
                        }
                    }
                }
            }
        }).start();

    }

    public static void setGameObject(int id,GameObject s, int x, int y) {
        Game game = MainServer.getGameByConnectionId(id);
        game.getGameMap().setGameObject(x,y,s);
        for (Player p : game.getPlayers()) {
            if (p.getConnectionId()!=id){
                MainServer.send(p.getConnectionId(), "setGameObject", List.of(x,y,s));
            }
        }
    }

    public static void addToUpdate(int id, boolean byDay, int x, int y) {
        Game game = MainServer.getGameByConnectionId(id);
        if (byDay) game.addToUpdateByDayObjects((Updatable) game.getGameMap().getGameObject(x,y));
        else game.addToUpdateByTimeObjects((Updatable) game.getGameMap().getGameObject(x,y));
    }

    public static void watered(int id, int x, int y) {
        Game game = MainServer.getGameByConnectionId(id);
        GameObject obj = game.getGameMap().getGameObject(x,y);
        if (obj instanceof Crop crop) {
            crop.setWatered(true);
        } else if (obj instanceof Tree tree) {
            tree.setWatered(true);
        }
        for (Player p : game.getPlayers()) {
            if (p.getConnectionId()!=id){
                MainServer.send(p.getConnectionId(), "watered", List.of(x,y));
            }
        }
    }

    public static void questDone(int connectionID, String questName, String username) {
        Game game = MainServer.getGameByConnectionId(connectionID);
        for (Player p : game.getPlayers()) {
            if (p.getConnectionId()!=connectionID){
                MainServer.send(p.getConnectionId(), "questDone", List.of(questName,username));
            }
        }
    }

    public static void updateShop(int id, String shopName, String productName, int quantity) {
        Game game = MainServer.getGameByConnectionId(id);
        for(Building building : game.getGameMap().getBuildings()) {
            if(building.getName().equals(shopName)){
                Shop shop = (Shop) building;
                shop.getProducts().put(productName,quantity);
            }
        }
        for (Player p : game.getPlayers()) {
            if (p.getConnectionId()!=id){
                MainServer.send(p.getConnectionId(), "updateShop", List.of(shopName,productName,quantity));
            }
        }
    }

    public static void updateMoney(int id, int money) {
        Game game = MainServer.getGameByConnectionId(id);
        for (Player p : game.getPlayers()) {
            if (p.getConnectionId()==id){
                p.setMoney1(money);
                for (Player p1 : game.getPlayers()) {
                    MainServer.send(p1.getConnectionId(), "updateMoney", List.of(p.getUsername(),p.getMoney()));
                }
            }
        }
    }
    public static int getLevelByXp(int xp) {
        if (xp >= 0 && xp < 100) return 0;
        else if (xp >= 100 && xp < 300) return 1;
        else if (xp >= 300 && xp < 600) return 2;
        else if (xp >= 600 && xp < 1000) return 3;
        else return 4;
    }
}
