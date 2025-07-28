package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class TalkMessage extends Command {
    public String toUsername;
    public String message;

    public TalkMessage() {}

    public TalkMessage(String toUsername, String message) {
        this.toUsername = toUsername;
        this.message = message;
    }
}
