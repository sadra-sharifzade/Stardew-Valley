package com.stardewValley.client;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.FrameworkMessage;
import com.esotericsoftware.kryonet.Listener;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.stardewValley.models.commands.Command;
import com.stardewValley.models.commands.SimpleObject;
import com.stardewValley.models.commands.SimpleList;
import com.stardewValley.models.commands.clientCommands.RegisterUser;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;
import com.stardewValley.models.commands.serverCommands.LoginStatus;
import com.stardewValley.views.LobbyView;
import com.stardewValley.views.MainMenuView;
import com.stardewValley.views.RegisterMenuView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class GameClient extends Game {
    private Client client;
    private static SpriteBatch batch;
    private static GameClient instance;
    private static User currentUser;
    private static Music currentMusic;
    BlockingQueue<Object> responseQueue = new ArrayBlockingQueue<>(10);


    public Client getClient() {return client;}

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
                response = (SimpleObject) instance.responseQueue.poll(3, TimeUnit.SECONDS);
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
        client = new Client();
        registerClasses(client.getKryo());

        client.addListener(new Listener() {
            public void received(Connection connection, Object object) {
                handleCommand(connection, object);
            }
        });

        client.start();
        new Thread(() -> {
            try {
                client.connect(5000, "localhost", 54555, 54777);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
        this.setScreen(new RegisterMenuView());

    }

    private void handleCommand(Connection connection, Object object) {
        //TODO if(object instanceof command)...
        if (object instanceof SimpleList) {
            String requestType = ((SimpleList) object).requestType;
            List objects = (List)((SimpleList)object).deserialize();
            if (requestType.equals("updateOnlinePlayers")) {
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        int tries = 0;
                        while (!(instance.getScreen() instanceof MainMenuView) && tries < 10000000) {
                            tries++;
                        }
                        if ((instance.getScreen() instanceof MainMenuView)) ((MainMenuView) instance.getScreen()).updateOnlinePlayers((List<String>) objects);
                    }
                });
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
                        if ((instance.getScreen() instanceof LobbyView)) ((LobbyView)instance.getScreen()).updateInfo((LobbyWrapper) simpleObject.value);
                    }
                });
                return;
            }
        }
        if (!(object instanceof FrameworkMessage)) instance.responseQueue.add(object);
    }

    private void registerClasses(com.esotericsoftware.kryo.Kryo kryo) {
        //TODO register commands
        kryo.register(SimpleObject.class);
        kryo.register(RegisterUser.class);
        kryo.register(LoginStatus.class);
        kryo.register(SimpleList.class);
        kryo.register(byte[].class);
        kryo.register(Result.class);
        kryo.register(LobbyWrapper.class);
        kryo.register(List.class);
        kryo.register(ArrayList.class);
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
}
