package models.buildings;

import models.livingThing.Animal;

import java.util.ArrayList;

public class Coop extends AnimalHolder {
    public Coop(int x, int y, int width, int height,String name) {
        super(x, y, width, height,name);
        capacity = switch (name){
            case "coop" -> 4;
            case "big coop" -> 8;
            case "deluxe coop" -> 12;
            default -> throw new IllegalArgumentException("Invalid coop name");
        };
        remainingCapacity = capacity;
    }
}
