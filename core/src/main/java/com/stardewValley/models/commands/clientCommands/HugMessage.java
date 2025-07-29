package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class HugMessage extends Command {
    private String targetUsername;

    public HugMessage() {
    }

    public HugMessage(String targetUsername) { this.targetUsername = targetUsername;}
    public String getTargetUsername() { return targetUsername; }
}

