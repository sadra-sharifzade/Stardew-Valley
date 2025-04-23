package views;

import controllers.RegisterMenuController;
import models.Result;
import java.util.Scanner;
import java.util.regex.Matcher;
import models.enums.RegisterMenuCommands;

public class RegisterMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        String command = scanner.nextLine().trim();
        Matcher matcher;

        if ((matcher = RegisterMenuCommands.REGISTER.getMatcher(command)) != null) {
            return RegisterMenuController.register(
                    matcher.group("username"),
                    matcher.group("password"),
                    matcher.group("confirmPassword"),
                    matcher.group("nickname"),
                    matcher.group("email"),
                    matcher.group("gender"),
                    scanner
            );

        } else if ((matcher = RegisterMenuCommands.ENTER_MENU.getMatcher(command)) != null) {
            return AppView.EnterMenu(matcher.group("menu"));

        } else if (RegisterMenuCommands.EXIT_MENU.getMatcher(command) != null) {
            return AppView.exit();

        } else if (RegisterMenuCommands.SHOW_CURRENT_MENU.getMatcher(command) != null) {
            return AppView.showCurrentMenu();

        } else {
            return AppView.invalidCommand();

        }

    }

}
