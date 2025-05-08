package controllers;

import models.App;
import models.Result;
import models.User;
import models.enums.Menu;

public class MainMenuController {
    public static Result logout(){
        //fek konam taghir mikhad(isLogedIn in User?)
        App.getCurrentUser().setLoggedIn(false);
        App.setCurrentUser(null);
        App.setCurrentMenu(Menu.REGISTER_LOGIN_MENU);
        return new Result(true,"");

    }
}
