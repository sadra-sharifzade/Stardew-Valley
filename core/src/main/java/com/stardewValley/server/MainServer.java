package com.stardewValley.server;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.esotericsoftware.kryonet.Server;
import com.stardewValley.models.Game;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.stardewValley.models.commands.Command;
import com.stardewValley.models.commands.SimpleObject;
import com.stardewValley.models.commands.SimpleSerialized;
import com.stardewValley.models.commands.clientCommands.RegisterUser;
import com.stardewValley.models.commands.serverCommands.LoginStatus;
import com.stardewValley.server.controllers.RegisterLoginController;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class MainServer {
    private Server server;
    private static MainServer instance;
    private ArrayList<User> onlineUser;
    private ConcurrentHashMap<Integer, Game> activeGames;

    public MainServer() throws IOException {
        server = new Server();
        instance = this;
        DBHelper.initializeDatabase();
        registerClasses(server.getKryo());
        server.addListener(new Listener() {
            public void received(Connection connection, Object object) {
                handleCommand(connection, object);
            }

            public void connected(Connection connection) {
                //TODO doing basic handshake
                System.out.println(connection.getRemoteAddressTCP());

            }

            public void disconnected(Connection connection) {
                //TODO start timer
            }
        });

        server.bind(54555, 54777);
        server.start();
        System.out.println("Server started.");
    }

    private void handleCommand(Connection connection, Object object) {
        //TODO if (object instanceof command) ...
        if (object instanceof SimpleObject) {
            SimpleObject simpleObject = (SimpleObject) object;
            if (simpleObject.requestType.equals("checkUsernameUnique")){
                send(connection, "isUsernameUnique", RegisterLoginController.checkUsernameUnique((String)simpleObject.value));
            } else if (simpleObject.requestType.equals("getUserSecurityQuestion")) {
                User user = DBHelper.getUserByUsername((String)simpleObject.value);
                if (user != null) send(connection, "userSecurityQuestionIndex", user.getQuestion().getKey());
                else send(connection, "userSecurityQuestionIndex", -1);
            } else if (simpleObject.requestType.equals("defaultLogin")) {
                send(connection, "loginNow", RegisterLoginController.checkToken((String)simpleObject.value));
            }
        } else if (object instanceof RegisterUser) send(connection,"userIdAfterRegister",RegisterLoginController.registerUser((RegisterUser) object));
        else if (object instanceof SimpleSerialized) {
            SimpleSerialized simpleObject = (SimpleSerialized) object;
            List objs = (List) simpleObject.deserialize();
            if (simpleObject.requestType.equals("forgetPassword")){
                send(connection, "securityQuestionCheck", RegisterLoginController.checkSecurityQuestion((String) objs.get(0), (String) objs.get(1)));
            }  else if (simpleObject.requestType.equals("changePassword")) {
                RegisterLoginController.changePassword((String) objs.get(0), (String) objs.get(1));
            } else if (simpleObject.requestType.equals("login")) {
                send(connection, "loginStatus", RegisterLoginController.login((String)objs.get(0),(String)objs.get(1)));
            }
        }
    }

    private void registerClasses(com.esotericsoftware.kryo.Kryo kryo) {
        //TODO register all command classes
        kryo.register(SimpleObject.class);
        kryo.register(RegisterUser.class);
        kryo.register(LoginStatus.class);
        kryo.register(SimpleSerialized.class);
        kryo.register(byte[].class);
        kryo.register(Result.class);
    }

    public static void main(String[] args) throws IOException {
        new MainServer();
    }

    public static void send(Connection connection, Command command) {connection.sendTCP(command);}

    public static void send(Connection connection, String requestType, Object object) {
        connection.sendTCP(new SimpleObject(requestType, object));
    }


}
