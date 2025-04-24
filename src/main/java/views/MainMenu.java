package views;

import controllers.MainMenuController;
import models.Result;
import models.enums.LoginMenuCommands;
import models.enums.MainMenuCommands;
import java.util.Scanner;
import java.util.regex.Matcher;

public class MainMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        String command = scanner.nextLine().trim();
        Matcher matcher;

        if ((matcher = MainMenuCommands.LOGOUT.getMatcher(command)) != null) {
            return MainMenuController.logout(scanner);

        } else if ((matcher = MainMenuCommands.ENTER_MENU.getMatcher(command)) != null) {
            return AppView.EnterMenu(matcher.group("menu"));

        } else if (MainMenuCommands.EXIT_MENU.getMatcher(command) != null) {
            return AppView.exit();

        } else if (MainMenuCommands.SHOW_CURRENT_MENU.getMatcher(command) != null) {
            return AppView.showCurrentMenu();

        } else {
            return AppView.invalidCommand();

        }

    }

}