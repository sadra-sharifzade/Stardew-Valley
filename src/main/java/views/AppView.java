package views;

import models.*;
import models.enums.*;
import java.util.Scanner;

public class AppView {
    public static void run() {
        Scanner scanner = new Scanner(System.in);
        do {
            String message = App.getCurrentMenu().checkCommand(scanner).message();
        } while (App.getCurrentMenu() != Menu.EXIT_MENU);
    }

    public static Result exit() {
        App.setCurrentMenu(Menu.EXIT_MENU);
        return new Result(true, "");
    }

    public static Result showCurrentMenu() {
        return new Result(true, "You are now in " + App.getCurrentMenu().name());
    }

    //BacheHa Please Edit this part, menu is a string!
    public static Result EnterMenu(String menu) {
        if (App.getCurrentMenu() == Menu.MAIN_MENU) {
            App.setCurrentMenu(menu);
            return new Result(true, "You are now in " + App.getCurrentMenu().name());
        }
        return new Result(false, "You are not in Main Menu");
    }

    public static Result invalidCommand() {
        return new Result(false, "Invalid command");
    }
}
