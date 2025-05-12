package models.buildings;

import models.livingThing.Animal;

import java.util.ArrayList;

public class Barn extends AnimalHolder {
    public Barn(int x, int y, int width, int height,String name) {
        super(x, y, width, height,name);
        capacity = switch (name){
            case "barn" -> 4;
            case "big barn" -> 8;
            case "deluxe barn" -> 12;
            default -> throw new IllegalArgumentException("Invalid barn name");
        };
        remainingCapacity = capacity;
    }


}
