package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class BuyFlowerMessage extends Command {
    private String targetUsername;

    public BuyFlowerMessage() {
    }

    public BuyFlowerMessage(String targetUsername) { this.targetUsername = targetUsername; }
    public String getTargetUsername() { return targetUsername; }
}
