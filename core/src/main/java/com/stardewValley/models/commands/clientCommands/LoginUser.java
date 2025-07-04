package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class LoginUser extends Command {
    public String username;
    public String password;
    public boolean stayLoggedIn;
    public LoginUser(String username, String password, boolean stayLoggedIn) {
        this.username = username;
        this.password = password;
        this.stayLoggedIn = stayLoggedIn;
    }
    public LoginUser() {}
}
