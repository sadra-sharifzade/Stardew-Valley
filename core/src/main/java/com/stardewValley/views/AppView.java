package com.stardewValley.views;

import com.stardewValley.models.App;
import com.stardewValley.models.Result;
import com.stardewValley.models.enums.Menu;

import java.util.Scanner;

public class AppView {
    public static void run() {
        Scanner scanner = new Scanner(System.in);
        do {
            String message = App.getCurrentMenu().checkCommand(scanner).getMessage();
            System.out.println(message);
        } while (App.getCurrentMenu() != Menu.EXIT_MENU);
    }

    public static Result exit() {
        switch (App.getCurrentMenu()) {
            case REGISTER_LOGIN_MENU -> App.setCurrentMenu(Menu.EXIT_MENU);
            case MAIN_MENU -> App.setCurrentMenu(Menu.REGISTER_LOGIN_MENU);
            case PROFILE_MENU, GAME_MENU -> App.setCurrentMenu(Menu.MAIN_MENU);
        }
        return new Result(true, "");
    }

    public static Result showCurrentMenu() {
        return new Result(true, "You are now in " + App.getCurrentMenu().name());
    }

    public static Result EnterMenu(String menu) {
        if (App.getCurrentMenu() == Menu.MAIN_MENU) {
            switch (menu) {
                case "game menu":
                    App.setCurrentMenu(Menu.GAME_MENU);
                    break;
                case "register/login menu":
                    App.setCurrentMenu(Menu.REGISTER_LOGIN_MENU);
                    break;
                case "profile menu":
                    App.setCurrentMenu(Menu.PROFILE_MENU);
                    break;
                default:
                    return new Result(false, "Invalid menu!");
            }
            return new Result(true, "You are now in " + App.getCurrentMenu().name());
        } else if (menu.equals("main menu")) {
            App.setCurrentMenu(Menu.MAIN_MENU);
            return new Result(true, "You are now in " + App.getCurrentMenu().name());
        }
        return new Result(false, "You should first enter main menu!");
    }

    public static Result invalidCommand() {
        return new Result(false, "Invalid command");
    }
}
