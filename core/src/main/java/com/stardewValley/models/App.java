package models;

import models.enums.Menu;

import java.util.ArrayList;

public class App {
    private static final ArrayList<User> users = new ArrayList<>();
    private static Menu currentMenu = Menu.REGISTER_LOGIN_MENU;
    private static Game game;
    private static boolean isGameStarted = false;
    private static User currentUser;

    public static Game getCurrentGame() {
        return game;
    }

    public static void setCurrentGame(Game currentGame) {
        App.game = currentGame;
    }

    public static Menu getCurrentMenu() {return currentMenu;}

    public static void setCurrentMenu(Menu currentMenu) {App.currentMenu = currentMenu;}

    public static ArrayList<User> getUsers() {return users;}

    public static void addUser(User user) {
        App.users.add(user);
    }

    public static User getUser(String username) {
        for (User user : App.users) {
            if (user.getUsername().equals(username)) return user;
        }
        return null;
    }

    public static boolean isIsGameStarted() {
        return isGameStarted;
    }

    public static void setIsGameStarted(boolean isGameStarted) {
        App.isGameStarted = isGameStarted;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User currentUser) {
        App.currentUser = currentUser;
    }

    public static void clearUsers() {
        users.clear();
    }

    private void importUsers() {}

    private Game startGame(int id) {return null;}

}
