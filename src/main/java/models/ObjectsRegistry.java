package models;
import com.opencsv.CSVReader;
import models.enums.Season;
import models.livingThing.Fish;
import models.naturalResources.ForagingCrops;
import models.naturalResources.ForagingMinerals;
import models.naturalResources.ForagingSeed;
import models.naturalResources.ForagingTrees;

import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class ObjectsRegistry {
    private static final Map<String, GameObject> registry = new HashMap<>();

    public static void loadObjectsFromCSV() {
        try (CSVReader reader = new CSVReader(new FileReader("allObjects.csv"))) {
            String[] nextLine;
            reader.readNext(); // Skip header

            while ((nextLine = reader.readNext()) != null) {
                String name = nextLine[0].toLowerCase();
                String type = nextLine[1].toLowerCase();
                int shopPrice = Integer.parseInt(nextLine[2]);
                int sellPrice = Integer.parseInt(nextLine[3]);
                int energy = Integer.parseInt(nextLine[4]);
                String representation = nextLine[5];

                GameObject obj = switch (type) {
                    case "fish" -> new Fish(shopPrice, sellPrice, energy, representation,name,Season.valueOf(nextLine[6]));
                    case "foraging crop" -> new ForagingCrops(shopPrice, sellPrice, energy, representation, name, Season.valueOf(nextLine[6]));
                    case "foraging minerals" -> new ForagingMinerals(shopPrice,sellPrice,energy,representation,name);
                    case "foraging seed" -> new ForagingSeed(shopPrice, sellPrice, energy, representation,name,Season.valueOf(nextLine[6]));
                    case "foraging tree" -> new ForagingTrees(shopPrice,sellPrice,energy,representation,name);
                    case "simple" -> new GameObject(shopPrice, sellPrice, energy, representation,name);
                    case "placeable" -> new Placeable(shopPrice, sellPrice, energy, representation,name);
                    default -> null;
                };

                registry.put(name, obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static GameObject create(String name) {
        GameObject template = registry.get(name.toLowerCase());
        if (template == null) throw new IllegalArgumentException("Unknown object: " + name);
        try {
            return template.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
}
