package com.stardewValley.models.livingThing;

import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.AnimalHolder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class Animal extends GameObject implements Updatable {
    private final Player owner;
    private List<String> products = new ArrayList<String>();
    private String givenName;
    private String requiredBuilding;
    private boolean isFed;
    private boolean isPetted;
    private HashMap<GameObject, String> currentProductQualities = new HashMap<>();

    public Animal(String name, String givenName, Player owner) {
        super(0, 0, 0, "\u001B[36m" + name.substring(0, 2).toUpperCase() + "\u001B[30m", name);
        switch (name) {
            case "chicken" -> {
                products = List.of("egg", "large egg");
                requiredBuilding = "coop";
                shopPrice = 800;
            }
            case "duck" -> {
                products = List.of("duck egg", "large duck egg");
                requiredBuilding = "big coop";
                shopPrice = 1200;
            }
            case "rabbit" -> {
                products = List.of("wool", "rabbit leg");
                requiredBuilding = "deluxe coop";
                shopPrice = 8000;
            }
            case "dinosaur" -> {
                products = List.of("dinosaur egg");
                requiredBuilding = "big coop";
                shopPrice = 14000;
            }
            case "cow" -> {
                products = List.of("milk", "large milk");
                requiredBuilding = "barn";
                shopPrice = 1500;
            }
            case "goat" -> {
                products = List.of("goat milk", "large goat milk");
                requiredBuilding = "big barn";
                shopPrice = 4000;
            }
            case "sheep" -> {
                products = List.of("wool");
                requiredBuilding = "deluxe barn";
                shopPrice = 8000;
            }
            case "pig" -> {
                products = List.of("truffle");
                requiredBuilding = "deluxe barn";
                shopPrice = 16000;
            }
        }
        this.owner = owner;
        this.givenName = givenName;
    }

    public GameObject getProduct(String product) {
        for (GameObject object : currentProductQualities.keySet()) {
            if (object.getName().equals(product)) {
                return object;
            }
        }
        return null;
    }

    public void removeProduct(GameObject product) {
        currentProductQualities.remove(product);
    }

    public HashMap<GameObject, String> getCurrentProductQualities() {return currentProductQualities;}

    public void setCurrentProductQualities(HashMap<GameObject, String> currentProductQualities) {
        this.currentProductQualities = currentProductQualities;
    }

    @Override
    public void update() {

    }

    @Override
    public void update(Game game) {
        GameMap map = game.getGameMap();
        if (!(map.getTile(this.getX(), this.getY()).getArea() instanceof AnimalHolder)) {
            owner.increaseAnimalFriendship(this, -20);
        }
        if (!isPetted) {
            owner.increaseAnimalFriendship(this, owner.getAnimalFriendships().get(this) / 200 - 10);
        }
        isPetted = false;
        if (isFed) {
            int friendship = owner.getAnimalFriendships().get(this);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            double probability = (((double) friendship) / 1000) * (0.5 + 0.5 * random.nextDouble());
            double coefficient;
            String quality;
            if (probability < 0.5) {
                coefficient = 1;
                quality = "normal";
            } else if (probability < 0.7) {
                coefficient = 1.25;
                quality = "silver";
            } else if (probability < 0.9) {
                coefficient = 1.5;
                quality = "gold";
            } else {
                coefficient = 2;
                quality = "iridium";
            }
            if (products.size() > 1 && friendship > 100
                && random.nextDouble() < ((double) friendship + (150 * (0.5 + random.nextDouble()))) / 1500) {
                GameObject obj = ObjectsRegistry.create(products.get(1));
                obj.setSellPrice((int) (obj.getSellPrice() * coefficient));
                currentProductQualities.put(obj, quality);
            } else {
                GameObject obj = ObjectsRegistry.create(products.get(0));
                obj.setSellPrice((int) (obj.getSellPrice() * coefficient));
                currentProductQualities.put(obj, quality);
            }
        } else owner.increaseAnimalFriendship(this, -20);
        isFed = false;
    }

    public boolean isFed() {return isFed;}

    public void setFed(boolean fed) {isFed = fed;}

    public boolean isPetted() {return isPetted;}

    public void setPetted(boolean petted) {isPetted = petted;}

    public String getGivenName() {return givenName;}

    public void setGivenName(String givenName) {this.givenName = givenName;}

    public String getRequiredBuilding() {return requiredBuilding;}

    public void setRequiredBuilding(String requiredBuilding) {this.requiredBuilding = requiredBuilding;}
}
