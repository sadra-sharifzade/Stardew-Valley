package views;

import controllers.RegisterLoginMenuController;
import models.Result;
import models.enums.RegisterLoginMenuCommands;

import java.util.Scanner;
import java.util.regex.Matcher;

public class RegisterLoginMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        String command = scanner.nextLine().trim();
        Matcher matcher;

        if ((matcher = RegisterLoginMenuCommands.REGISTER.getMatcher(command)) != null) {
            return RegisterLoginMenuController.register(
                    matcher.group("username"),
                    matcher.group("password"),
                    matcher.group("passwordConfirm"),
                    matcher.group("nickname"),
                    matcher.group("email"),
                    matcher.group("gender"),
                    scanner
            );

        } else if ((matcher = RegisterLoginMenuCommands.ENTER_MENU.getMatcher(command)) != null) {
            return AppView.EnterMenu(matcher.group("menuName"));

        } else if ((matcher = RegisterLoginMenuCommands.LOGIN.getMatcher(command)) != null) {
            return RegisterLoginMenuController.login(
                    matcher.group("username"),
                    matcher.group("password"),
                    command.contains("–stay-logged-in")
            );

        } else if ((matcher = RegisterLoginMenuCommands.FORGET_PASSWORD.getMatcher(command)) != null) {
            return RegisterLoginMenuController.forgetPassword(
                    matcher.group("username"),
                    scanner
            );

        } else if (RegisterLoginMenuCommands.EXIT_MENU.getMatcher(command) != null) {
            return AppView.exit();

        } else if (RegisterLoginMenuCommands.SHOW_CURRENT_MENU.getMatcher(command) != null) {
            return AppView.showCurrentMenu();

        } else {
            return AppView.invalidCommand();

        }

    }

}
