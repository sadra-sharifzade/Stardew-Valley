package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class SendGiftMessage extends Command {
    private  String receiverUsername;
    private  String itemName;
    private  int amount;

    public SendGiftMessage(String receiverUsername, String itemName, int amount) {
        this.receiverUsername = receiverUsername;
        this.itemName = itemName;
        this.amount = amount;
    }

    public SendGiftMessage() {
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getItemName() {
        return itemName;
    }

    public int getAmount() {
        return amount;
    }
}
