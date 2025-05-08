package models.buildings;

import models.livingThing.Animal;

import java.util.ArrayList;

public class Coop extends Building {
    ArrayList<Animal> animals;
    int capacity;

    public Coop(int x, int y, int width, int height) {
        super(x, y, width, height);
    }
}
