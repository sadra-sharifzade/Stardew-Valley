package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public abstract class Artisan extends GameObject implements Updatable {
    private final int processingTime; //in hours
    int remainingTime;
    HashMap<String ,Integer> ingredients = new HashMap<>();
    String outputGameObjectName;

    public Artisan(int shopPrice, int sellPrice, int energy, String representation, String name,int processingTime, HashMap<String, Integer> ingredients,
                   String outputGameObjectName) {
        super(shopPrice, sellPrice, energy, representation, name);
        this.processingTime = processingTime;
        this.remainingTime = processingTime;
        this.ingredients = ingredients;
        this.outputGameObjectName = outputGameObjectName;
    }
}
