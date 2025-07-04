package com.stardewValley.models;

public class Gift {
    private final String name;
    private final int amount;
    private double rate;
    private int id;
    private int idCounter = 1;

    public Gift(String name, int amount) {
        this.name = name;
        this.amount = amount;
        this.rate = 0;  // Default rating is 0
        this.id = idCounter++;
    }

    public String getName() {
        return name;
    }

    public int getAmount() {
        return amount;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    // Other methods as necessary
}
