package com.stardewValley.models.commands.serverCommands;

import com.stardewValley.models.Result;
import com.stardewValley.models.commands.clientCommands.RegisterUser;

public class LoginStatus {
    public Result result;
    public String tokenCookie;
    public RegisterUser registerUser;
    public LoginStatus() {}
    public LoginStatus(Result rs, String tokenCookie, RegisterUser registerUser) {
        this.result = rs;
        this.tokenCookie = tokenCookie;
        this.registerUser = registerUser;
    }
}
