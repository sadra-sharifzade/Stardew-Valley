package com.stardewValley.views;

import com.stardewValley.controllers.ProfileMenuController;
import com.stardewValley.models.Result;
import com.stardewValley.models.enums.ProfileMenuCommands;

import java.util.Scanner;
import java.util.regex.Matcher;

public class ProfileMenu implements AppMenu {
    @Override
    public Result check(Scanner scanner) {
        String command = scanner.nextLine().trim();
        Matcher matcher;

        if ((matcher = ProfileMenuCommands.CHANGE_USERNAME.getMatcher(command)) != null) {
            return ProfileMenuController.changeUsername(matcher.group("username"));

        } else if ((matcher = ProfileMenuCommands.CHANGE_NICKNAME.getMatcher(command)) != null) {
            return ProfileMenuController.changeNickname(matcher.group("nickname"));

        } else if ((matcher = ProfileMenuCommands.CHANGE_EMAIL.getMatcher(command)) != null) {
            return ProfileMenuController.changeEmail(matcher.group("email"));

        } else if ((matcher = ProfileMenuCommands.CHANGE_PASSWORD.getMatcher(command)) != null) {
            return ProfileMenuController.changePassword(
                    matcher.group("newPassword"),
                    matcher.group("oldPassword")
            );

        } else if ((matcher = ProfileMenuCommands.USER_INFO.getMatcher(command)) != null) {
            return ProfileMenuController.showUserInfo();

        } else if ((matcher = ProfileMenuCommands.EXIT_MENU.getMatcher(command)) != null) {
            return AppView.exit();

        } else if ((matcher = ProfileMenuCommands.SHOW_CURRENT_MENU.getMatcher(command)) != null) {
            return AppView.showCurrentMenu();

        } else {
            return AppView.invalidCommand();

        }

    }

}
