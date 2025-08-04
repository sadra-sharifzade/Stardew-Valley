package com.stardewValley.models;

import com.stardewValley.client.controllers.ClientGameController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Artisan extends GameObject implements Updatable {

    private ArrayList<artisanItem> items = new ArrayList<artisanItem>();
    private GameObject outputObject;
    private boolean isGettable = false;

    public Artisan(String name) {
        super(0, 0, 0, name, name);
        switch (name) {
            case "bee house" -> items.add(new artisanItem(56, Map.of(), "honey"));
            case "cheese press" -> {
                items.add(new artisanItem(3, Map.of("milk", 1, "large milk", 1), "cheese"));
                items.add(new artisanItem(3, Map.of("goat milk", 1, "large goat milk", 1), "goat cheese"));
            }
            case "keg" -> {
                items.add(new artisanItem(14, Map.of("wheat", 1), "beer"));
                items.add(new artisanItem(10, Map.of("rice", 1), "vinegar"));
                items.add(new artisanItem(2, Map.of("coffee bean", 5), "coffee"));
                items.add(new artisanItem(56, Map.of("vegetable", 1), "juice", 2, 0, 2.25, 0));
                items.add(new artisanItem(10, Map.of("honey", 1), "mead"));
                items.add(new artisanItem(42, Map.of("hops", 1), "pale ale"));
                items.add(new artisanItem(98, Map.of("fruit", 1), "wine", 1.75, 0, 3, 0));
            }
            case "dehydrator" -> {
                items.add(new artisanItem(14, Map.of("mushroom", 5), "dried mushrooms", 0, 50, 7.5, 25));
                items.add(new artisanItem(14, Map.of("fruit", 5), "dried fruit", 0, 75, 7.5, 25));
                items.add(new artisanItem(14, Map.of("grapes", 5), "raisins"));
            }
            case "charcoal kiln" -> items.add(new artisanItem(1, Map.of("wood", 10), "coal"));
            case "loom" -> items.add(new artisanItem(4, Map.of("wool", 1), "cloth"));
            case "mayonnaise machine" -> {
                items.add(new artisanItem(3, Map.of("duck egg", 1), "duck mayonnaise"));
                items.add(new artisanItem(3, Map.of("dinosaur egg", 1), "dinosaur mayonnaise"));
                items.add(new artisanItem(3, Map.of("egg", 1, "large egg", 1), "mayonnaise"));
            }
            case "oil maker" -> {
                items.add(new artisanItem(6, Map.of("truffle", 1), "truffle oil"));
                items.add(new artisanItem(6, Map.of("corn", 1, "sunflower seeds", 1, "sunflower", 1), "oil"));
            }
            case "preserves jar" -> {
                items.add(new artisanItem(42, Map.of("fruit", 1), "jelly", 2, 0, 2, 50));
                items.add(new artisanItem(6, Map.of("vegetable", 1), "pickles", 1.75, 0, 2, 50));
            }
            case "fish smoker" -> items.add(new artisanItem(1, Map.of("fish", 1, "coal", 1), "smoked fish"));
            case "furnace" -> items.add(new artisanItem(4, Map.of("ore", 5, "coal", 1), "bar"));
            default -> throw new RuntimeException("Unknown artisan item: " + name);
        }


    }

    public ArrayList<artisanItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<artisanItem> items) {
        this.items = items;
    }

    public GameObject getOutputObject() {return outputObject;}

    public void setOutputObject(GameObject outputObject) {this.outputObject = outputObject;}

    public boolean isGettable() {return isGettable;}

    public void setGettable(boolean gettable) {isGettable = gettable;}

    @Override
    public void update() {
        for (artisanItem item : items) {
            if (item.outputGameObjectName.equals(outputObject.getName())) {
                item.remainingTime--;
                if (item.remainingTime <= 0) {
                    item.remainingTime = item.processingTime;
                    isGettable = true;
                    ClientGameController.game.removeFromUpdateByTimeObjects(this);
                }
                break;
            }
        }
    }

    @Override
    public void update(Game game) {
    }

    public class artisanItem {
        private final int processingTime; //in hours
        public Map<String, Integer> ingredients = new HashMap<>();
        public String outputGameObjectName;
        public double energyACoefficient;
        public int energyBCoefficient;
        public double sellACoefficient;
        public int sellBCoefficient;
        int remainingTime;

        public artisanItem(int processingTime, Map<String, Integer> ingredients,
                           String outputGameObjectName) {
            this.processingTime = processingTime;
            this.remainingTime = processingTime;
            this.ingredients = ingredients;
            this.outputGameObjectName = outputGameObjectName;
        }

        public artisanItem(int processingTime, Map<String, Integer> ingredients,
                           String outputGameObjectName, double energyACoefficient, int energyBCoefficient,
                           double sellACoefficient, int sellBCoefficient) {
            this.processingTime = processingTime;
            this.remainingTime = processingTime;
            this.ingredients = ingredients;
            this.outputGameObjectName = outputGameObjectName;
            this.energyACoefficient = energyACoefficient;
            this.energyBCoefficient = energyBCoefficient;
            this.sellACoefficient = sellACoefficient;
            this.sellBCoefficient = sellBCoefficient;
        }
    }
}
