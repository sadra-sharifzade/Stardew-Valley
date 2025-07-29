
package com.stardewValley.models.commands.clientCommands;

import com.stardewValley.models.commands.Command;

public class RateGiftMessage extends Command {
    private  int giftId;
    private  double rate;

    public RateGiftMessage(int giftId, double rate) {
        this.giftId = giftId;
        this.rate = rate;
    }

    public RateGiftMessage() {
    }

    public int getGiftId() {
        return giftId;
    }

    public double getRate() {
        return rate;
    }
}
