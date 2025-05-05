package models;

import models.enums.Menu;

import java.util.ArrayList;

public class App {
    private static final ArrayList<User> users = new ArrayList<>();
    private static Menu currentMenu;

    public static Game getGame() {
        return game;
    }

    public static void setGame(Game game) {
        App.game = game;
    }

    private static Game game = new Game();
    private static boolean isGameStarted = false;

    public static Menu getCurrentMenu() {return currentMenu;}

    public static void setCurrentMenu(Menu currentMenu) {App.currentMenu = currentMenu;}
    public static ArrayList<User> getUsers() {return users;}
    private void importUsers(){}

    private Game startGame(int id){return null;}

    private static User currentUser;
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

    public static void setCurrentUser(User currentUser) { App.currentUser = currentUser;
    }

}
