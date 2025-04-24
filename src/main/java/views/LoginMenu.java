package views;

import controllers.LoginMenuController;
import models.Result;
import models.enums.LoginMenuCommands;
import java.util.Scanner;
import java.util.regex.Matcher;

public class LoginMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        String command = scanner.nextLine();
        Matcher matcher;

        if ((matcher = LoginMenuCommands.LOGIN.getMatcher(command)) != null) {
            return LoginMenuController.login(
                    matcher.group("username"),
                    matcher.group("password"),
                    matcher.group("stayLoggedIn")
            );

        } else if ((matcher = LoginMenuCommands.FORGET_PASSWORD.getMatcher(command)) != null) {
            return LoginMenuController.forgetPassword(
                    matcher.group("username"),
                    scanner
            );

        } else if ((matcher = LoginMenuCommands.ENTER_MENU.getMatcher(command)) != null) {
            return AppView.EnterMenu(matcher.group("menu"));

        } else if ((matcher = LoginMenuCommands.EXIT_MENU.getMatcher(command)) != null) {
            return AppView.exit();

        } else if ((matcher = LoginMenuCommands.SHOW_CURRENT_MENU.getMatcher(command)) != null) {
            return AppView.showCurrentMenu();

        } else {
            return AppView.invalidCommand();
        }
    }
}
