package com.stardewValley.models;

public class Trade {
    private static int nextId = 1;

    private final int id;
    private final boolean isOffer; // true = offer, false = request
    private final int amount;
    private final GameObject item;

    private final Integer price; // If money is used (nullable)
    private final GameObject targetItem; // If item-to-item
    private final Integer targetAmount;

    private final Player sender;
    private final Player receiver;
    private boolean isSeen = false;
    private String status = "pending"; // accepted / rejected / pending

    public Trade(boolean isOffer, Player sender, Player receiver,
                 GameObject item, int amount,
                 Integer price, GameObject targetItem, Integer targetAmount) {
        this.id = nextId++;
        this.isOffer = isOffer;
        this.sender = sender;
        this.receiver = receiver;
        this.item = item;
        this.amount = amount;
        this.price = price;
        this.targetItem = targetItem;
        this.targetAmount = targetAmount;
    }

    public int getId() {
        return id;
    }

    public boolean isOffer() {
        return isOffer;
    }

    public boolean isSeen() {
        return isSeen;
    }

    public void markSeen() {
        this.isSeen = true;
    }

    public Player getSender() {
        return sender;
    }

    public Player getReceiver() {
        return receiver;
    }

    public GameObject getItem() {
        return item;
    }

    public int getAmount() {
        return amount;
    }

    public Integer getPrice() {
        return price;
    }

    public GameObject getTargetItem() {
        return targetItem;
    }

    public Integer getTargetAmount() {
        return targetAmount;
    }

    public String getStatus() {
        return status;
    }

    public void accept() {
        this.status = "accepted";
    }

    public void reject() {
        this.status = "rejected";
    }

    public boolean isMoneyTrade() {
        return price != null;
    }

    public boolean isItemToItemTrade() {
        return targetItem != null && targetAmount != null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Trade ID: ").append(id).append(" | Type: ").append(isOffer ? "Offer" : "Request")
                .append(" | From: ").append(sender.getUsername()).append(" -> ").append(receiver.getUsername())
                .append(" | Item: ").append(item.getName()).append(" x").append(amount);
        if (price != null) {
            sb.append(" | For Money: ").append(price);
        } else if (targetItem != null) {
            sb.append(" | For Item: ").append(targetItem.getName()).append(" x").append(targetAmount);
        }
        sb.append(" | Status: ").append(status);
        return sb.toString();
    }
}
