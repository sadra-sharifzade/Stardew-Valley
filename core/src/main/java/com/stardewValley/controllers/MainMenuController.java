package com.stardewValley.controllers;

import com.stardewValley.models.App;
import com.stardewValley.models.Result;
import com.stardewValley.models.enums.Menu;

public class MainMenuController {
    public static Result logout() {
        //fek konam taghir mikhad(isLogedIn in User?)
        //App.getCurrentUser().setLoggedIn(false);
        App.setCurrentUser(null);
        App.setCurrentMenu(Menu.REGISTER_LOGIN_MENU);
        return new Result(true, "");

    }
}
