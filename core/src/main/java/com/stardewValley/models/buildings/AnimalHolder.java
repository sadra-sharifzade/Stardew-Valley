package com.stardewValley.models.buildings;

import com.stardewValley.models.livingThing.Animal;

import java.util.ArrayList;

public abstract class AnimalHolder extends Building {
    protected ArrayList<Animal> animals = new ArrayList<>();
    protected int capacity;
    protected int remainingCapacity;

    public AnimalHolder(int x, int y, int width, int height, String name) {
        super(x, y, width, height, name);
    }

    public ArrayList<Animal> getAnimals() {return animals;}

    public int getCapacity() {return capacity;}

    public int getRemainingCapacity() {return remainingCapacity;}

    public void decreaseRemainingCapacity() {remainingCapacity--;}

    public void addAnimal(Animal animal) {animals.add(animal);}
}
