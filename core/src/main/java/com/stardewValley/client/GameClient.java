package com.stardewValley.client;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.FrameworkMessage;
import com.esotericsoftware.kryonet.Listener;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.client.controllers.GiftUI;
import com.stardewValley.client.controllers.MapController;
import com.stardewValley.client.views.*;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.Area;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.buildings.Lake;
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

import java.io.IOException;
import java.util.*;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import static com.stardewValley.client.controllers.ClientGameController.game;
import static com.stardewValley.client.controllers.ClientGameController.player;

public class GameClient extends Game {
    private Client client;
    private static SpriteBatch batch;
    private static GameClient instance;
    private static User currentUser;
    private static Music currentMusic;
    private static ClientGameController controller;
    BlockingQueue<Object> responseQueue = new ArrayBlockingQueue<>(10);


    public Client getClient() {return client;}

    public static ClientGameController getController() {return controller;}

    public static void setController(ClientGameController controller) {
        GameClient.controller = controller;
    }

    public static SpriteBatch getBatch() {return batch;}

    public static GameClient getInstance() {return instance;}

    public static User getCurrentUser() {return currentUser;}

    public static void setCurrentUser(User currentUser) {GameClient.currentUser = currentUser;}

    public static Music getCurrentMusic() {return currentMusic;}

    public static void setCurrentMusic(Music currentMusic) {GameClient.currentMusic = currentMusic;}

    public static <T> T sendAndWaitForResponse(Command request, Class<T> responseType) {
        instance.client.sendTCP(request);
        ArrayList<Object> otherResponses = new ArrayList<>();
        T response = null;
        while (true) {
            try {
                response = responseType.cast(instance.responseQueue.poll(3, TimeUnit.SECONDS));
                //instance.responseQueue.addAll(otherResponses);
                return response;
            } catch (ClassCastException e) {
                otherResponses.add(response);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static <T> T sendAndWaitForResponse(String requestType, Object value, Class<T> responseType) {
        send(requestType, value);
        ArrayList<Object> otherResponses = new ArrayList<>();
        T response = null;
        while (true) {
            try {
                response = responseType.cast(instance.responseQueue.poll(3, TimeUnit.SECONDS));
                //instance.responseQueue.addAll(otherResponses);
                return response;
            } catch (ClassCastException e) {
                otherResponses.add(response);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static SimpleObject sendAndWaitForResponse(Command request, String responseType) {
        instance.client.sendTCP(request);
        ArrayList<Object> otherResponses = new ArrayList<>();
        SimpleObject response = null;
        while (true) {
            try {
                response = (SimpleObject) instance.responseQueue.poll(3, TimeUnit.SECONDS);
                if (!Objects.equals(response.requestType, responseType)) {
                    otherResponses.add(response);
                    continue;
                }
                //instance.responseQueue.addAll(otherResponses);
                return response;
            } catch (ClassCastException e) {
                otherResponses.add(response);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static SimpleObject sendAndWaitForResponse(String requestType, Object value, String responseType) {
        send(requestType, value);
        ArrayList<Object> otherResponses = new ArrayList<>();
        SimpleObject response = null;
        while (true) {
            try {
                response = (SimpleObject) instance.responseQueue.poll(10, TimeUnit.SECONDS);
                if (response == null) return response;
                if (!Objects.equals(response.requestType, responseType)) {
                    otherResponses.add(response);
                    continue;
                }
                return response;
            } catch (ClassCastException e) {
                otherResponses.add(response);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public static void send(Command command) {
        instance.client.sendTCP(command);
    }

    public static void send(String requestType, Object request) {
        if (request instanceof List || request instanceof Map.Entry) {
            instance.client.sendTCP(new SimpleList(request, requestType));
        } else instance.client.sendTCP(new SimpleObject(requestType, request));
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        instance = this;
        client = new Client(64 * 10 * 1024, 20 * 1024 * 1024);
        registerClasses(client.getKryo());
        ObjectsRegistry.loadObjects();
        client.addListener(new Listener() {
            public void received(Connection connection, Object object) {
                handleCommand(connection, object);
            }
        });
        client.addListener(new Listener() {
            @Override
            public void disconnected(Connection connection) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        Screen screen = instance.getScreen();
                        instance.setScreen(
                            new MessageMenuView("You got disconnected from the game! Trying to reconnect..."));
                        screen.dispose();
                    }
                });
                new Thread(() -> {
                    for (int i=0;i<5;i++){
                        try {
                            Thread.sleep(5000);
                            client.connect(15000, "localhost", 54555, 54777);
                            if (currentUser != null) send("reconnect", currentUser.getId());
                            break;
                        } catch (IOException e) {
                            e.printStackTrace();
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }).start();
            }
        });

        client.start();
        Thread update = new Thread(() -> {
            while (true) {
                try {
                    client.update(250);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
                try {
                    Thread.sleep(10);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        update.setDaemon(true);
        update.start();
        new Thread(() -> {
            try {
                client.connect(15000, "localhost", 54555, 54777);
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        setScreen(new RegisterMenuView());
                    }
                });
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();


    }

    private void handleCommand(Connection connection, Object object) {
        if (object instanceof SimpleList) {
            String requestType = ((SimpleList) object).requestType;
            List objects = (List) ((SimpleList) object).deserialize();
            if (requestType.equals("updateOnlinePlayers")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        int tries = 0;
                        while (!(instance.getScreen() instanceof MainMenuView) && tries < 10000000) {
                            tries++;
                        }
                        if ((instance.getScreen() instanceof MainMenuView))
                            ((MainMenuView) instance.getScreen()).updateOnlinePlayers((List<String>) objects);
                    }
                });
                return;
            } else if (requestType.equals("startWalking")) {
                controller.startWalk((List<Integer>) objects);
                return;
            } else if (requestType.equals("stopWalking")) {
                controller.stopWalking((List<Float>) objects);
                return;
            } else if (requestType.equals("changePlayerConnectionId")) {
                ClientGameController.game.changePlayerConnectionId((int) objects.get(0), (int) objects.get(1), false);
                return;
            }else if (requestType.equals("addFriendships")) {
                String senderUsername= (String) objects.get(0);
                String recieverUsername= (String) objects.get(1);
                int amount = (int)objects.get(2);
                controller.addFriendship(senderUsername,recieverUsername,amount);
                return;
            }else if (requestType.equals("giftHistory")){
                List<List<Gift>> history = (List<List<Gift>>) ((SimpleList) object).deserialize();
                Gdx.app.postRunnable(() -> {
                    GiftUI.getInstance().showGiftHistory(history.get(0), history.get(1));
                });
                return;
            }else if (requestType.equals("updateInventory")) {
                String itemName = (String) objects.get(0);
                int delta = (int) objects.get(1);
                Inventory inv = GameView.getPlayer().getInventory();
                if (delta > 0) {
                    inv.addToInventory(itemName, delta);
                } else {
                    inv.removeFromInventory(itemName, -delta);
                }
                return;
            } else if (requestType.equals("setGameObject")) {
                game.getGameMap().setGameObject((int) objects.get(0),(int) objects.get(1),(GameObject) objects.get(2));
                return;
            } else if (requestType.equals("tileGroundChanged")) {
                controller.changeGround(objects);
                return;
            } else if (requestType.equals("watered")){
                controller.watered((int)objects.get(0),(int)objects.get(1));
                return;
            } else if (requestType.equals("questDone")){
                NPC.endQuest((String)objects.get(0),(String)objects.get(1));
                return;
            } else if (requestType.equals("updateShop")) {
                controller.updateShop((String) objects.get(0), (String) objects.get(1), (int) objects.get(2));
                return;
            } else if (requestType.equals("updateMoney")) {
                controller.updateMoney((String) objects.get(0), (int) objects.get(1));
                return;
            }

        } else if (object instanceof SimpleObject) {
            SimpleObject simpleObject = (SimpleObject) object;
            if (simpleObject.requestType.equals("updateLobby")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        int tries = 0;
                        while (!(instance.getScreen() instanceof LobbyView) && tries < 10000000) {
                            tries++;
                        }
                        if ((instance.getScreen() instanceof LobbyView))
                            ((LobbyView) instance.getScreen()).updateInfo((LobbyWrapper) simpleObject.value);
                    }
                });
                return;
            } else if (simpleObject.requestType.equals("gameGenerated")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        int tries = 0;
                        while (!(instance.getScreen() instanceof MessageMenuView) && tries < 10000000) {
                            tries++;
                        }
                        if ((instance.getScreen() instanceof MessageMenuView))
                            ((MessageMenuView) instance.getScreen()).end(
                                (com.stardewValley.models.Game) ((SimpleList) simpleObject.value).deserialize());
                    }
                });
                return;
            } else if (simpleObject.requestType.equals("chooseMap")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        Screen screen = instance.getScreen();
                        instance.setScreen(new ChooseMapView());
                        screen.dispose();
                    }
                });
                return;
            } else if (simpleObject.requestType.equals("playerLeft")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        Screen screen = instance.getScreen();
                        instance.setScreen(new MainMenuView());
                        screen.dispose();
                    }
                });
                return;
            } else if (simpleObject.requestType.equals("firedFromGame")) {
                if ((int) simpleObject.value == player.getConnectionId()) {
                    Gdx.app.postRunnable(new Runnable() {
                        public void run() {
                            Screen screen = instance.getScreen();
                            instance.setScreen(new MainMenuView());
                            screen.dispose();
                        }
                    });
                }
                else {
                    ClientGameController.game.removePlayer((int)simpleObject.value);
                }
                return;
            } else if (simpleObject.requestType.equals("voteForExit")) {
                controller.voteForExit((String) simpleObject.value);
                return;
            } else if (simpleObject.requestType.equals("terminateGame")) {
                controller.terminateGame();
                return;
            } else if (simpleObject.requestType.equals("startForceTerminate")) {
                controller.startForceTerminate((int)simpleObject.value);
                return;
            } else if (simpleObject.requestType.equals("addToPublicChat")) {
                controller.addToPublicChat((String)simpleObject.value);
                return;
            } else if (simpleObject.requestType.equals("addToPrivateChat")) {
                controller.addToPrivateChat((String)simpleObject.value);
                return;
            }else if (simpleObject.requestType.equals("incomingTalk")) {
                Gdx.app.postRunnable(() -> {
                    showIncomingTalkWindow((String) simpleObject.value);
                });
                return;
            }
            else if (simpleObject.requestType.equals("talkResult")) {
                Gdx.app.postRunnable(() -> {
                    Dialog d = new Dialog("Message", GameAssetManager.getInstance().getSkin());
                    d.text((String) simpleObject.value).button("OK");
                    d.show(GameView.hudStage);
                });
                return;
            }else if (simpleObject.requestType.equals("giftSent")) {
                Gdx.app.postRunnable(() -> {
                    GiftUI.getInstance().showNotification((String) simpleObject.value);
                });
                return;
            }
            else if (simpleObject.requestType.equals("giftRated")) {
                Gdx.app.postRunnable(() -> {
                    GiftUI.getInstance().showNotification((String) simpleObject.value);
                });
                return;
            }
            else if (simpleObject.requestType.equals("giftError")) {
                Gdx.app.postRunnable(() -> {
                    GiftUI.getInstance().showNotification((String) simpleObject.value);
                });
                return;
            }
            else if (simpleObject.requestType.equals("newGiftNotification")) {
                Gdx.app.postRunnable(() -> {
                    GiftUI.getInstance().showNotification((String) simpleObject.value);
                });
                return;
            }else if (simpleObject.requestType.equals("hugSuccess")
                || simpleObject.requestType.equals("flowerSent")
                || simpleObject.requestType.equals("marriageRequested")
                || simpleObject.requestType.equals("marriageAccepted")
                || simpleObject.requestType.equals("marriageRejected")
                ||simpleObject.requestType.equals("error")) {
                Gdx.app.postRunnable(() -> GiftUI.getInstance().showNotification((String)simpleObject.value));
                return;
            }
            else if (simpleObject.requestType.equals("newHugNotification")
                || simpleObject.requestType.equals("newFlowerNotification")) {
                Gdx.app.postRunnable(() -> GiftUI.getInstance().showNotification((String)simpleObject.value));
                return;
            }else if (simpleObject.requestType.equals("marriageRequestNotification")) {
                String message = (String) simpleObject.value;

                    String[] parts = message.split(" ");
                    String username = parts[0];
                    String ring = parts[4];

                    Gdx.app.postRunnable(() ->
                        GiftUI.getInstance().showMarriageProposalDialog(username, ring));

                return;
            } else if (simpleObject.requestType.equals("map")) {
                GameMap map = (GameMap)((SimpleList)simpleObject.value).deserialize();
                ThreadLocalRandom random = ThreadLocalRandom.current();
                Gdx.app.postRunnable(() -> {
                    ClientGameController.game.setGameMap(map);
                    ClientGameController.game.getDateAndTime().setTime(9);
                    game.getDateAndTime().nextDayClient(game);
                    game.setCurrentWeather(game.getNextDayWeather());
                    game.getDateAndTime().setDayOfWeek(game.getDateAndTime().getDayOfWeek().next());
                    GameView.showWeatherAndSeason();
                    player.setEnergy(player.getIsPassedOut() ? 150 : 200);
                    player.setIsPassedOut(false);
                    player.setUpgradedToolToday(false);
                    for (String npc : player.getNpcGiveGift().keySet()) {
                        if (random.nextBoolean() && player.getNpcGiveGift().get(npc)) {
                            player.getInventory().addToInventory(NPC.getByName(npc).getFavorites().get(0), 1);
                        }
                    }
                });
                return;
            } else if (simpleObject.requestType.equals("tomorrowWeather")) {
                game.setNextDayWeather((Weather) simpleObject.value);
                return;
            } else if (simpleObject.requestType.equals("leaveLobby")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        Screen screen = instance.getScreen();
                        instance.setScreen(new LobbyMenuView());
                        screen.dispose();
                    }
                });
                return;
            }







        }
        if (!(object instanceof FrameworkMessage)) instance.responseQueue.add(object);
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
        kryo.register(com.stardewValley.models.Game.class);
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

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
    }

    @Override
    public void render() {
        super.render();
    }

    @Override
    public void pause() {
        super.pause();
    }

    @Override
    public void resume() {
        super.resume();
    }

    @Override
    public void dispose() {
        super.dispose();
        client.stop();
    }

    private void showIncomingTalkWindow(String message) {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window window = new Window("New Message", skin);
        window.pad(20);
        window.add(new Label(message, skin)).pad(10).row();
        TextButton okButton = new TextButton("OK", skin);
        okButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                window.remove();
            }
        });
        window.add(okButton).padTop(10);
        window.pack();

        Table container = new Table();
        container.setFillParent(true);
        container.add(window);
        GameView.hudStage.addActor(container);
    }

}
