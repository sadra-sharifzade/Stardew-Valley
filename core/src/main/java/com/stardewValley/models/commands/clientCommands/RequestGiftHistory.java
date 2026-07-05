
package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class RequestGiftHistory extends Command {
    private  String username;

    public RequestGiftHistory( ) {
    }

    public RequestGiftHistory(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
