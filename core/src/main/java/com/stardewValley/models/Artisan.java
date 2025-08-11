package com.stardewValley.models;

import com.stardewValley.client.controllers.ClientGameController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Artisan extends GameObject implements Updatable {

    private ArrayList<artisanItem> items = new ArrayList<artisanItem>();
    private HashMap<GameObject, Integer> currentGameObjects = new HashMap<>();
    private artisanItem currentItem;
    private GameObject outputObject;
    private boolean isGettable = false;
    private boolean isWorking = false;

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
                items.add(new artisanItem(10, Map.of("honey", 1), "mead"));
                items.add(new artisanItem(42, Map.of("hops", 1), "pale ale"));
            }
            case "dehydrator" -> {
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
                items.add(new artisanItem(42, Map.of("grapes", 1), "jelly", 2, 0, 2, 50));
                items.add(new artisanItem(6, Map.of("blue jazz", 1), "pickles", 1.75, 0, 2, 50));
            }
            case "fish smoker" -> items.add(new artisanItem(1, Map.of("fish", 1, "coal", 1), "smoked fish"));
            case "furnace" -> items.add(new artisanItem(4, Map.of("ore", 5, "coal", 1), "bar"));
            default -> throw new RuntimeException("Unknown artisan item: " + name);
        }


    }

    public artisanItem getCurrentItem() {return currentItem;}

    public ArrayList<artisanItem> getItems() {
        return items;
    }

    public void addGameObject(GameObject gameObject, int quantity) {
        for (GameObject gameObject2 : currentGameObjects.keySet()) {
            if (gameObject2.getName().equals(gameObject.getName())) {
                currentGameObjects.put(gameObject2, quantity + currentGameObjects.get(gameObject2));
                if (currentGameObjects.get(gameObject2) == 0) currentGameObjects.remove(gameObject2);
                return;
            }
        }
        currentGameObjects.put(gameObject, quantity);
    }

    public boolean isWorking() {return isWorking;}

    public void setWorking(boolean working) {isWorking = working;}

    public HashMap<GameObject, Integer> getCurrentGameObjects() {return currentGameObjects;}

    public void setItems(ArrayList<artisanItem> items) {
        this.items = items;
    }

    public GameObject getOutputObject() {return outputObject;}

    public void setOutputObject(GameObject outputObject) {
        this.outputObject = outputObject;
        if (name.equals("furnace") || name.equals("fish smoker")) {
            currentItem = items.get(0);
            return;
        }
        if(outputObject!=null) {
            for (artisanItem item : items) {
                if (item.outputGameObjectName.equals(outputObject.getName())) {
                    currentItem = item;
                }
            }
        } else currentItem = null;
    }

    public boolean isGettable() {return isGettable;}

    public void setGettable(boolean gettable) {isGettable = gettable;}

    public List<String> getPlaceableItems() {
        List<String> placeableItems = new ArrayList<>();
        for (artisanItem item : items) {
            placeableItems.addAll(item.ingredients.keySet());
        }
        return placeableItems;
    }

    @Override
    public void update() {
        if (currentItem!=null) {
            currentItem.remainingTime--;
            if (currentItem.remainingTime <= 0) {
                currentItem.remainingTime = currentItem.processingTime;
                isGettable = true;
                isWorking = false;
                ClientGameController.game.removeFromUpdateByTimeObjects(this);
            }
        }
    }

    @Override
    public void update(Game game) {
    }

    public List<String> getCurrentObjectNames() {
        List<String> objectNames = new ArrayList<>();
        for (GameObject gameObject : currentGameObjects.keySet()) {
            objectNames.add(gameObject.getName());
        }
        return objectNames;
    }

    public boolean isEnough(String s) {
        for (artisanItem item : items) {
            for (String itemName : item.ingredients.keySet()) {
                if (itemName.equals(s)) {
                    if (item.ingredients.get(itemName) <= getCurrentObjectQuantity(s)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public int getCurrentObjectQuantity(String name) {
        for (GameObject gameObject : currentGameObjects.keySet()) {
            if (gameObject.getName().equals(name)) {
                return currentGameObjects.get(gameObject);
            }
        }
        return 0;
    }

    public class artisanItem {
        public final int processingTime; //in hours
        public Map<String, Integer> ingredients = new HashMap<>();
        public String outputGameObjectName;
        public double energyACoefficient;
        public int energyBCoefficient;
        public double sellACoefficient;
        public int sellBCoefficient;
        public int remainingTime;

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
