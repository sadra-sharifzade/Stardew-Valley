package com.stardewValley.server.controllers;

import com.esotericsoftware.kryonet.Connection;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Lobby;
import com.stardewValley.models.User;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;
import com.stardewValley.server.MainServer;
import com.stardewValley.util.RandomGenerator;

import java.util.ArrayList;
import java.util.List;

public class LobbyController {
    public static void createLobby(Connection connection, List<String> objs) {
        String lobbyID = RandomGenerator.generateRandomString(10, true);
        Lobby lobby =
            new Lobby(objs.get(0), lobbyID, Boolean.parseBoolean(objs.get(1)),
                      Boolean.parseBoolean(objs.get(2)), objs.get(3), Integer.parseInt(objs.get(4)));
        MainServer.addLobby(lobby);
        MainServer.joinLobby(Integer.parseInt(objs.get(4)), lobbyID);
        sendLobbyInfo(connection, lobby);
    }

    public static void leaveLobby(Connection connection) {
        User user = MainServer.getUserById(MainServer.getUserIdByConnectionId(connection.getID()));
        Lobby lobby = user.getCurrentLobby();
        user.setCurrentLobby(new Lobby());
        if (user.getId() == lobby.getAdminId()) {
            if (lobby.getPlayerIds().isEmpty()) {
                MainServer.removeLobby(lobby);
                MainServer.sendUpdatedPlayers();
                return;
            } else {
                lobby.setAdminId(lobby.getPlayerIds().get(0));
                lobby.getPlayerIds().remove(0);
            }
        } else {
            int x = lobby.getPlayerIds().size();
            for (int i = 0; i < x; i++) {
                if (lobby.getPlayerIds().get(i) == user.getId()) {
                    lobby.getPlayerIds().remove(i);
                    break;
                }
            }
        }
        MainServer.sendUpdatedLobby(lobby.getAdminId());
        for (int i : lobby.getPlayerIds()) {
            MainServer.sendUpdatedLobby(i);
        }
        MainServer.sendUpdatedPlayers();
    }

    public static void sendLobbyInfo(Connection connection, Lobby lobby) {
        MainServer.send(connection, "lobbyInfo", new LobbyWrapper(lobby));
    }

    public static void joinLobby(Connection connection, String lobbyID) {
        MainServer.joinLobby(MainServer.getUserIdByConnectionId(connection.getID()), lobbyID);
        Lobby lobby = MainServer.getLobby(lobbyID);
        MainServer.send(connection, "joinedLobbyInfo", new LobbyWrapper(lobby));
    }

    public static List<LobbyWrapper> getAllLobbiesInfo() {
        List<LobbyWrapper> lobbies = new ArrayList<LobbyWrapper>();
        for (Lobby l: MainServer.getActiveLobbiesById().values()){
            try {
                lobbies.add(new LobbyWrapper(l));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return lobbies;
    }


}
