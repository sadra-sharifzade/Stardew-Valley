package com.stardewValley.models;

import com.opencsv.CSVReader;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.models.buildings.ShippingBin;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.livingThing.Fish;
import com.stardewValley.models.naturalResources.*;
import com.stardewValley.models.tools.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ObjectsRegistry {
    public static final Map<String, GameObject> registry = new HashMap<>();
    public static final List<String> fishList =
            List.of("angler", "blue discus", "crimsonfish", "dorado", "flounder", "ghostfish", "glacierfish", "herring",
                    "legend", "lionfish", "midnight carp", "perch", "rainbow trout", "salmon", "sardine", "shad",
                    "squid", "sunfish", "tilapia", "tuna");
    public static final List<String> fruitList =
            List.of("ancient fruit", "apple", "apricot", "banana", "blackberry", "blueberry", "cactus fruit", "cherry",
                    "coconut", "cranberries", "crystal fruit", "grape", "hot pepper", "mango", "melon", "orange",
                    "peach", "pineapple", "pomegranate", "powdermelon", "qi fruit", "rhubarb", "salmonberry",
                    "spice berry", "starfruit", "strawberry", "wild plum");
    public static final List<String> vegetableList =
            List.of("amaranth", "artichoke", "beet", "bok choy", "broccoli", "carrot", "cauliflower", "corn",
                    "eggplant", "garlic", "green bean", "hops", "kale", "parsnip", "potato", "pumpkin", "radish",
                    "red cabbage", "summer squash", "tomato", "unmilled rice", "wheat", "yam");
    public static final List<String> mushroomsList = List.of("common mushroom", "purple mushroom", "red mushroom");
    public static final List<String> oresList = List.of("gold ore", "iron ore", "copper ore", "iridium ore");

    public static void loadObjects() {
        try (CSVReader reader = new CSVReader(
                new InputStreamReader(new FileInputStream("core\\src\\main\\java\\com\\stardewValley\\models\\allObjects.csv"),
                                      StandardCharsets.UTF_8))) {
            String[] nextLine;
            reader.readNext();
            while ((nextLine = reader.readNext()) != null) {
                String name = nextLine[0].toLowerCase();
                String type = nextLine[1].toLowerCase();
                int shopPrice = Integer.parseInt(nextLine[2]);
                int sellPrice = Integer.parseInt(nextLine[3]);
                int energy = Integer.parseInt(nextLine[4]);
                String texturePath = nextLine[5];
                if (texturePath.equals("")) texturePath = "general";
                GameObject obj = switch (type) {
                    case "fishes" -> new Fish(shopPrice, sellPrice, energy, texturePath, name,
                                              Season.valueOf(nextLine[6].toUpperCase()));
                    case "foraging crop" -> new ForagingCrops(shopPrice, sellPrice, energy, texturePath, name,
                                                              Season.valueOf(nextLine[6].toUpperCase()));
                    case "foraging minerals" -> new ForagingMinerals(shopPrice, sellPrice, energy,
                                                                     "\u001B[34m" + texturePath + "\u001B[30m",
                                                                     name);
                    case "foraging seed" -> new ForagingSeed(shopPrice, sellPrice, energy, texturePath, name,
                                                             Season.valueOf(nextLine[6].trim().toUpperCase()));
                    case "foraging tree" ->
                            new ForagingTrees(shopPrice, sellPrice, energy, texturePath, name, nextLine[7]);
                    case "tree seed" -> new TreeSeed(shopPrice, sellPrice, energy, texturePath, name,
                                                     name.replace("sapling", "tree"));
                    case "simple" -> new GameObject(shopPrice, sellPrice, energy, texturePath, name);
                    case "placeable" -> new Placeable(shopPrice, sellPrice, energy, texturePath, name);
                    case "tree" ->
                            new Tree(texturePath, name, Season.valueOf(nextLine[6].toUpperCase()), nextLine[7],
                                     Integer.parseInt(nextLine[8]), nextLine[9]);
                    default -> null;
                };

                registry.put(name, obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        try (CSVReader reader = new CSVReader(new FileReader("core\\src\\main\\java\\com\\stardewValley\\models\\allCrops.csv"))) {
            String[] nextLine;
            reader.readNext();
            while ((nextLine = reader.readNext()) != null) {
                String name = nextLine[0].toLowerCase();
                String source = nextLine[1].toLowerCase();
                String stages = nextLine[2].toLowerCase();
                int totalHarvestTime = Integer.parseInt(nextLine[3]);
                boolean isOneTime = Boolean.parseBoolean(nextLine[4]);
                int regrowthTime = Integer.parseInt(nextLine[5]);
                int sellPrice = Integer.parseInt(nextLine[6]);
                int energy = Integer.parseInt(nextLine[8]);
                String season = nextLine[9].toUpperCase();
                ArrayList<Season> seasons = new ArrayList<>();
                ((ForagingSeed) registry.get(source)).setPlantName(name);
                for (String s : season.split(" & ")) {
                    seasons.add(Season.valueOf(s.toUpperCase()));
                }
                boolean canBecomeGiant = Boolean.parseBoolean(nextLine[10]);
                ArrayList<Integer> numbers = new ArrayList<>();

                for (String s : stages.split("-")) {
                    numbers.add(Integer.parseInt(s));
                }


                GameObject obj = new Crop(0, sellPrice, energy, "general", name,
                                          new CropData(source, numbers, totalHarvestTime, isOneTime, regrowthTime,
                                                       seasons, canBecomeGiant));

                registry.put(name, obj);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        //artisans
        registry.put("bee house", new Artisan("bee house"));
        registry.put("cheese press", new Artisan("cheese press"));
        registry.put("keg", new Artisan("keg"));
        registry.put("dehydrator", new Artisan("dehydrator"));
        registry.put("charcoal kiln", new Artisan("charcoal kiln"));
        registry.put("loom", new Artisan("loom"));
        registry.put("mayonnaise machine", new Artisan("mayonnaise machine"));
        registry.put("oil maker", new Artisan("oil maker"));
        registry.put("preserves jar", new Artisan("preserves jar"));
        registry.put("fish smoker", new Artisan("fish smoker"));
        registry.put("furnace", new Artisan("furnace"));
        //tools
        registry.put("hoe", new Hoe());
        registry.put("axe", new Axe());
        registry.put("bamboo pole", new BambooPole());
        registry.put("fiberglass rod", new FiberglassRod());
        registry.put("iridium rod", new IridiumRod());
        registry.put("milk pail", new MilkPail());
        registry.put("pickaxe", new Pickaxe());
        registry.put("scythe", new Scythe());
        registry.put("shear", new Shear());
        registry.put("training rod", new TrainingRod());
        registry.put("watering can", new WateringCan());

        //empty
        registry.put("empty", new GameObject(0, 0, 0, "", "empty"));
        //shipping bin
        registry.put("shipping bin", new ShippingBin());


    }

    public static Crop getRandomCrop(Season season) {
        ArrayList<Crop> crops = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof Crop && ((Crop) o).getCropData().getSeasons().contains(season)) {
                crops.add((Crop) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(crops.size());
        return (Crop) create(crops.get(random));
    }

    public static ForagingCrops getRandomForagingCrop(Season season) {
        ArrayList<ForagingCrops> crops = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof ForagingCrops && (((ForagingCrops) o).getSeason().equals(season) ||
                    ((ForagingCrops) o).getSeason().equals(Season.SPECIAL))) {
                crops.add((ForagingCrops) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(crops.size());
        return (ForagingCrops) create(crops.get(random));
    }

    public static ForagingMinerals getRandomForagingMineral() {
        ArrayList<ForagingMinerals> minerals = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof ForagingMinerals) {
                minerals.add((ForagingMinerals) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(minerals.size());
        return (ForagingMinerals) create(minerals.get(random));
    }

    public static ForagingSeed getRandomForagingSeed(Season season) {
        ArrayList<ForagingSeed> seeds = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof ForagingSeed && (((ForagingSeed) o).getSeason().equals(season) ||
                    ((ForagingSeed) o).getSeason().equals(Season.SPECIAL))) {
                seeds.add((ForagingSeed) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(seeds.size());
        return (ForagingSeed) create(seeds.get(random));
    }

    public static ForagingTrees getRandomForagingTree(Season season) {
        ArrayList<ForagingTrees> foragingTrees = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof ForagingTrees && (((ForagingTrees) o).getSeason().equals(season) ||
                    ((ForagingTrees) o).getSeason().equals(Season.SPECIAL))) {
                foragingTrees.add((ForagingTrees) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(foragingTrees.size());
        return (ForagingTrees) create(foragingTrees.get(random));
    }

    public static Tree getRandomTree(Season season) {
        ArrayList<Tree> trees = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof Tree &&
                    (((Tree) o).getSeason().equals(season) || ((Tree) o).getSeason().equals(Season.SPECIAL))) {
                trees.add((Tree) o);
            }
        }
        int random = ThreadLocalRandom.current().nextInt(trees.size());
        return (Tree) create(trees.get(random));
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

    public static GameObject create(GameObject template) {
        try {
            return template.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public static Fish getRandomFish(Season season, Player player) {
        ArrayList<Fish> fishes = new ArrayList<>();
        for (GameObject o : registry.values()) {
            if (o instanceof Fish && ((Fish) o).getSeason().equals(season)) {
                fishes.add((Fish) o);
            }
        }
        if (player.getFishingLevel() < 4) fishes.remove(switch (season) {
            case SPRING -> registry.get("legend");
            case SUMMER -> registry.get("crimsonfish");
            case WINTER -> registry.get("glacierfish");
            case FALL -> registry.get("angler");
            default -> throw new IllegalArgumentException("Unknown season: " + season);
        });
        int random = ThreadLocalRandom.current().nextInt(fishes.size());
        return (Fish) create(fishes.get(random));
    }
}
