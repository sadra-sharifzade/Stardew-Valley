package com.stardewValley.models;

import com.stardewValley.models.enums.Menu;

import java.util.ArrayList;

public class App {
    private static final ArrayList<Player> PLAYERS = new ArrayList<>();
    private static Menu currentMenu = Menu.REGISTER_LOGIN_MENU;
    private static Game game;
    private static boolean isGameStarted = false;
    private static Player currentPlayer;

    public static Game getCurrentGame() {
        return game;
    }

    public static void setCurrentGame(Game currentGame) {
        App.game = currentGame;
    }

    public static Menu getCurrentMenu() {return currentMenu;}

    public static void setCurrentMenu(Menu currentMenu) {App.currentMenu = currentMenu;}

    public static ArrayList<Player> getUsers() {return PLAYERS;}

    public static void addUser(Player player) {
        App.PLAYERS.add(player);
    }

    public static Player getUser(String username) {
        for (Player player : App.PLAYERS) {
            if (player.getUsername().equals(username)) return player;
        }
        return null;
    }

    public static boolean isIsGameStarted() {
        return isGameStarted;
    }

    public static void setIsGameStarted(boolean isGameStarted) {
        App.isGameStarted = isGameStarted;
    }

    public static Player getCurrentUser() {
        return currentPlayer;
    }

    public static void setCurrentUser(Player currentPlayer) {
        App.currentPlayer = currentPlayer;
    }

    public static void clearUsers() {
        PLAYERS.clear();
    }

    private void importUsers() {}

    private Game startGame(int id) {return null;}

}
