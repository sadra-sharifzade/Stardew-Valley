package com.stardewValley.models.enums;

import com.stardewValley.models.Result;
import com.stardewValley.views.*;

import java.util.Scanner;

public enum Menu {
    REGISTER_LOGIN_MENU(new GameMenu()),
    MAIN_MENU(new GameMenu()),
    GAME_MENU(new GameMenu()),
    PROFILE_MENU(new ProfileMenu()),
    EXIT_MENU(new ExitMenu());

    private final AppMenu menu;

    Menu(final AppMenu menu) {
        this.menu = menu;
    }

    public Result checkCommand(Scanner scanner) {
        return this.menu.check(scanner);
    }
}
