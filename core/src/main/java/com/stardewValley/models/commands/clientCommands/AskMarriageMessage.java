package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class AskMarriageMessage extends Command {
    private String targetUsername;
    private String ringName;

    public AskMarriageMessage() {
    }

    public AskMarriageMessage(String targetUsername, String ringName) {
        this.targetUsername = targetUsername; this.ringName = ringName;
    }
    public String getTargetUsername() { return targetUsername; }
    public String getRingName() { return ringName; }
}
