package models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class Artisan extends GameObject implements Updatable {

    private ArrayList<artisanItem> items = new ArrayList<artisanItem>();
    public class artisanItem{
        private final int processingTime; //in hours
        int remainingTime;
        public Map<String, Integer> ingredients = new HashMap<>();
        String outputGameObjectName;

        public artisanItem(int processingTime, Map<String, Integer> ingredients,
                           String outputGameObjectName) {
            this.processingTime = processingTime;
            this.remainingTime = processingTime;
            this.ingredients = ingredients;
            this.outputGameObjectName = outputGameObjectName;
        }
    }

    public ArrayList<artisanItem> getItems() {
        return items;
    }

    public void setItems(ArrayList<artisanItem> items) {
        this.items = items;
    }

    public Artisan(String name) {
        super(0, 0, 0, "AR", name);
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
                items.add(new artisanItem(56, Map.of("vegetable", 1), "juice"));
                items.add(new artisanItem(10, Map.of("honey", 1), "mead"));
                items.add(new artisanItem(42, Map.of("hops", 1), "pale ale"));
                items.add(new artisanItem(98, Map.of("fruit", 1), "wine"));
            }
            case "dehydrator" -> {
                //TODO it should be implemented as next morning!
                items.add(new artisanItem(14, Map.of("mushroom", 5), "dried mushrooms"));
                items.add(new artisanItem(14, Map.of("fruit", 5), "dried fruit"));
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
                items.add(new artisanItem(42, Map.of("fruit", 1), "jelly"));
                items.add(new artisanItem(6, Map.of("vegetable", 1), "pickles"));
            }
            case "fish smoker" -> items.add(new artisanItem(1, Map.of("fish", 1, "coal", 1), "smoked fish"));
            case "furnace" -> items.add(new artisanItem(4, Map.of("ore", 5, "coal", 1), "bar"));
            default -> throw new RuntimeException("Unknown artisan item: " + name);
        }





    }

    @Override
    public void update() {

    }
}
