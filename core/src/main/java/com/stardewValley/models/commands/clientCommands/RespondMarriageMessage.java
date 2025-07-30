package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class RespondMarriageMessage extends Command {
    private String senderUsername;
    private boolean accepted;

    public RespondMarriageMessage() {
    }

    public RespondMarriageMessage(String senderUsername, boolean accepted) {
        this.senderUsername = senderUsername; this.accepted = accepted;
    }
    public String getSenderUsername() { return senderUsername; }
    public boolean isAccepted() { return accepted; }
}
