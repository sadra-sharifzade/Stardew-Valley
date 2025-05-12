package models;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

public enum Recipe {
    CHERRY_BOMB(
            Map.of("copper ore", 4, "coal", 1),
            1, 0, 0, 0,
            "cherry Bomb",
            false),

    BOMB(
            Map.of("iron ore", 4, "coal", 1),
            2, 0, 0, 0,
            "bomb",
            false),

    MEGA_BOMB(
            Map.of("gold ore", 4, "coal", 1),
            3, 0, 0, 0,
            "mega Bomb",
            false),

    SPRINKLER(
            Map.of("copper bar", 1, "iron bar", 1),
            0, 1, 0, 0,
            "sprinkler",
            false),

    QUALITY_SPRINKLER(
            Map.of("iron bar", 1, "gold bar", 1),
            0, 2, 0, 0,
            "quality sprinkler",
            false),

    IRIDIUM_SPRINKLER(
            Map.of("gold bar", 1, "iridium bar", 1),
            0, 3, 0, 0,
            "iridium sprinkler",
            false),

    CHARCOAL_KILN(
            Map.of("wood", 20, "copper bar", 2),
            0, 0, 1, 0,
            "charcoal klin",
            false),

    FURNACE(
            Map.of("copper ore", 20, "stone", 25),
            0, 0, 0, 0,
            "furnace",
            false),

    SCARECROW(
            Map.of("wood", 50, "coal", 1, "fiber", 20),
            0, 0, 0, 0,
            "scarecrow",
            false),

    DELUXE_SCARECROW(
            Map.of("wood", 50, "coal", 1, "fiber", 20, "iridium ore", 1),
            0, 2, 0, 0,
            "deluxe scarecrow",
            false),

    BEE_HOUSE(
            Map.of("wood", 40, "coal", 8, "iron bar", 1),
            0, 1, 0, 0,
            "bee house",
            false),

    CHEESE_PRESS(
            Map.of("wood", 45, "stone", 45, "copper bar", 1),
            0, 2, 0, 0,
            "cheese press",
            false),

    KEG(
            Map.of("wood", 30, "copper bar", 1, "iron bar", 1),
            0, 3, 0, 0,
            "keg",
            false),

    LOOM(
            Map.of("wood", 60, "fiber", 30),
            0, 3, 0, 0,
            "loom",
            false),

    MAYONNAISE_MACHINE(
            Map.of("wood", 15, "stone", 15, "copper bar", 1),
            0, 0, 0, 0,
            "mayonnaise machine",
            false),

    OIL_MAKER(
            Map.of("wood", 100, "gold bar", 1, "iron bar", 1),
            0, 3, 0, 0,
            "oil maker",
            false),

    PRESERVES_JAR(
            Map.of("wood", 50, "stone", 40, "coal", 8),
            0, 2, 0, 0,
            "preserves jar",
            false),

    DEHYDRATOR(
            Map.of("wood", 30, "stone", 20, "fiber", 30),
            0, 0, 0, 0,
            "dehydrator",
            false),

    GRASS_STARTER(
            Map.of("wood", 1, "fiber", 1),
            0, 0, 0, 0,
            "grass starter",
            false),

    FISH_SMOKER(
            Map.of("wood", 50, "iron bar", 3, "coal", 10),
            0, 0, 0, 0,
            "fish smoker",
            false),

    MYSTIC_TREE_SEED(
            Map.of("Acorns", 5, "Maple Seeds", 5, "Pine Cones", 5, "Mahogany Seeds", 5),
            0, 0, 4, 0,
            "mystic tree seed",
            false),

    FRIED_EGG(
            Map.of("egg", 1),
            0, 0, 0, 0,
            "fried egg",
            true),
    //sardine : sadra
    BAKED_FISH(
            Map.of("sardine", 1, "salmon", 1, "wheat", 1),
            0, 0, 0, 0,
            "baked fish",
            true),

    SALAD(
            Map.of("leek", 1, "dandelion", 1),
            0, 0, 0, 0,
            "salad",
            true),

    OMELET(
            Map.of("egg", 1, "milk", 1),
            0, 0, 0, 0,
            "olmelet",
            true),

    PUMPKIN_PIE(
            Map.of("pumpkin", 1, "wheat flour", 1, "milk", 1, "sugar", 1),
            0, 0, 0, 0,
            "pumpkin pie",
            true),

    SPAGHETTI(
            Map.of("wheat flour", 1, "tomato", 1),
            0, 0, 0, 0,
            "spaghetti",
            true),

    PIZZA(
            Map.of("wheat flour", 1, "tomato", 1, "cheese", 1),
            0, 0, 0, 0,
            "pizza",
            true),

    TORTILLA(
            Map.of("corn", 1),
            0, 0, 0, 0,
            "tortilla",
            true),

    MAKI_ROLL(
            Map.of("fish", 1, "rice", 1, "fiber", 1),
            0, 0, 0, 0,
            "maki roll",
            true),

    TRIPLE_SHOT_ESPRESSO(
            Map.of("coffee", 3),
            0, 0, 0, 0,
            "triple shot espresso",
            true),

    COOKIE(
            Map.of("wheat flour", 1, "sugar", 1, "egg", 1),
            0, 0, 0, 0,
            "cookie",
            true),

    HASH_BROWNS(
            Map.of("potato", 1, "oil", 1),
            0, 0, 0, 0,
            "hash browns",
            true),

    PANCAKES(
            Map.of("wheat flour", 1, "egg", 1),
            0, 0, 2, 0,
            "pancakes",
            true),

    FRUIT_SALAD(
            Map.of("blueberry", 1, "melon", 1, "apricot", 1),
            0, 0, 0, 0,
            "fruit salad",
            true),

    RED_PLATE(
            Map.of("red cabbage", 1, "radish", 1),
            0, 0, 0, 0,
            "red plate",
            true),

    BREAD(
            Map.of("wheat flour", 1),
            0, 0, 0, 0,
            "bread",
            true),

    SALMON_DINNER(
            Map.of("salmon", 1, "amaranth", 1, "kale", 1),
            0, 0, 0, 0,
            "salmon dinner",
            true),

    VEGETABLE_MEDLEY(
            Map.of("tomato", 1, "beet", 1),
            0, 0, 2, 0,
            "vegetable medley",
            true),

    FARMERS_LUNCH(
            Map.of("Olmelet", 1, "parsnip", 1),
            0, 1, 0, 0,
            "farmer's lunch",
            true),

    SURVIVAL_BURGER(
            Map.of("bread", 1, "carrot", 1, "eggplant", 1),
            0, 0, 3, 0,
            "survival burger",
            true),

    DISH_O_THE_SEA(
            Map.of("sardine", 2, "hash browns", 1),
            0, 0, 0, 2,
            "dish o' the sea",
            true),

    SEAFOAM_PUDDING(
            Map.of("flounder", 1, "midnight carp", 1),
            0, 0, 0, 3,
            "seafoam pudding",
            true),

    MINERS_TREAT(
            Map.of("carrot", 2, "sugar", 1, "milk", 1),
            1, 0, 0, 0,
            "miner's treat",
            true);

    private final Map<String, Integer> ingredients;
    private final int miningRequiredLevel;
    private final int farmingRequiredLevel;
    private final int foragingRequiredLevel;
    private final int fishingRequiredLevel;
    private final String result;
    private final boolean isCooking;

    Recipe(Map<String, Integer> ingredients, int miningRequiredLevel,
           int farmingRequiredLevel, int foragingRequiredLevel, int fishingRequiredLevel,
           String result, boolean isCooking) {
        this.ingredients = ingredients;
        this.miningRequiredLevel = miningRequiredLevel;
        this.farmingRequiredLevel = farmingRequiredLevel;
        this.foragingRequiredLevel = foragingRequiredLevel;
        this.fishingRequiredLevel = fishingRequiredLevel;
        this.result = result;
        this.isCooking = isCooking;
    }

    public Map<String, Integer> getIngredients() { return ingredients; }
    public int getMiningRequiredLevel() { return miningRequiredLevel; }
    public int getFarmingRequiredLevel() { return farmingRequiredLevel; }
    public int getForagingRequiredLevel() { return foragingRequiredLevel; }
    public int getFishingRequiredLevel() { return fishingRequiredLevel; }
    public String getResult() { return result; }
    public boolean isCooking() { return isCooking; }

    public static Optional<Recipe> getByName(String name) {
        return Arrays.stream(values())
                .filter(r -> r.name().equalsIgnoreCase(name) || r.getResult().equalsIgnoreCase(name))
                .findFirst();
    }
}