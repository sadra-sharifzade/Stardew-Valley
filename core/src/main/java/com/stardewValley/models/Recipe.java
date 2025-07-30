package com.stardewValley.models;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

public enum Recipe {
    CHERRY_BOMB(
            Map.of("copper ore", 4, "coal", 1),
            1, 10, 10, 10,
            "cherry Bomb",
            false, 0),

    BOMB(
            Map.of("iron ore", 4, "coal", 1),
            2, 10, 10, 10,
            "bomb",
            false, 0),

    MEGA_BOMB(
            Map.of("gold ore", 4, "coal", 1),
            3, 10, 10, 10,
            "mega Bomb",
            false, 0),

    SPRINKLER(
            Map.of("copper bar", 1, "iron bar", 1),
            10, 1, 10, 10,
            "sprinkler",
            false, 0),

    QUALITY_SPRINKLER(
            Map.of("iron bar", 1, "gold bar", 1),
            10, 2, 10, 10,
            "quality sprinkler",
            false, 0),

    IRIDIUM_SPRINKLER(
            Map.of("gold bar", 1, "iridium bar", 1),
            10, 3, 10, 10,
            "iridium sprinkler",
            false, 0),

    CHARCOAL_KILN(
            Map.of("wood", 20, "copper bar", 2),
            10, 10, 1, 10,
            "charcoal kiln",
            false, 0),

    FURNACE(
            Map.of("copper ore", 20, "stone", 25),
            10, 10, 10, 10,
            "furnace",
            false, 0),

    SCARECROW(
            Map.of("wood", 50, "coal", 1, "fiber", 20),
            10, 10, 10, 10,
            "scarecrow",
            false, 0),

    DELUXE_SCARECROW(
            Map.of("wood", 50, "coal", 1, "fiber", 20, "iridium ore", 1),
            10, 2, 10, 10,
            "deluxe scarecrow",
            false, 0),

    BEE_HOUSE(
            Map.of("wood", 40, "coal", 8, "iron bar", 1),
            10, 1, 10, 10,
            "bee house",
            false, 0),

    CHEESE_PRESS(
            Map.of("wood", 45, "stone", 45, "copper bar", 1),
            10, 2, 10, 10,
            "cheese press",
            false, 0),

    KEG(
            Map.of("wood", 30, "copper bar", 1, "iron bar", 1),
            10, 3, 10, 10,
            "keg",
            false, 0),

    LOOM(
            Map.of("wood", 60, "fiber", 30),
            10, 3, 10, 10,
            "loom",
            false, 0),

    MAYONNAISE_MACHINE(
            Map.of("wood", 15, "stone", 15, "copper bar", 1),
            10, 10, 10, 10,
            "mayonnaise machine",
            false, 0),

    OIL_MAKER(
            Map.of("wood", 100, "gold bar", 1, "iron bar", 1),
            10, 3, 10, 10,
            "oil maker",
            false, 0),

    PRESERVES_JAR(
            Map.of("wood", 50, "stone", 40, "coal", 8),
            10, 2, 10, 10,
            "preserves jar",
            false, 0),

    DEHYDRATOR(
            Map.of("wood", 30, "stone", 20, "fiber", 30),
            10, 10, 10, 10,
            "dehydrator",
            false, 1000),

    GRASS_STARTER(
            Map.of("wood", 1, "fiber", 1),
            10, 10, 10, 10,
            "grass starter",
            false, 1000),

    FISH_SMOKER(
            Map.of("wood", 50, "iron bar", 3, "coal", 10),
            10, 10, 10, 10,
            "fish smoker",
            false, 10000),

    MYSTIC_TREE_SEED(
            Map.of("Acorns", 5, "Maple Seeds", 5, "Pine Cones", 5, "Mahogany Seeds", 5),
            10, 10, 4, 10,
            "mystic tree seeds",
            false, 0),

    FRIED_EGG(
            Map.of("egg", 1),
            0, 0, 0, 0,
            "fried egg",
            true, 0),
    BAKED_FISH(
            Map.of("sardine", 1, "salmon", 1, "wheat", 1),
            0, 0, 0, 0,
            "baked fish",
            true, 0),

    SALAD(
            Map.of("leek", 1, "dandelion", 1),
            0, 0, 0, 0,
            "salad",
            true, 0),

    OMELET(
            Map.of("egg", 1, "milk", 1),
            10, 10, 10, 10,
            "omelet",
            true, 100),

    PUMPKIN_PIE(
            Map.of("pumpkin", 1, "wheat flour", 1, "milk", 1, "sugar", 1),
            10, 10, 10, 10,
            "pumpkin pie",
            true, 100),

    SPAGHETTI(
            Map.of("wheat flour", 1, "tomato", 1),
            10, 10, 10, 10,
            "spaghetti",
            true, 100),

    PIZZA(
            Map.of("wheat flour", 1, "tomato", 1, "cheese", 1),
            10, 10, 10, 10,
            "pizza",
            true, 150),

    TORTILLA(
            Map.of("corn", 1),
            10, 10, 10, 10,
            "tortilla",
            true, 100),

    MAKI_ROLL(
            Map.of("fish", 1, "rice", 1, "fiber", 1),
            10, 10, 10, 10,
            "maki roll",
            true, 300),

    TRIPLE_SHOT_ESPRESSO(
            Map.of("coffee", 3),
            10, 10, 10, 10,
            "triple shot espresso",
            true, 5000),

    COOKIE(
            Map.of("wheat flour", 1, "sugar", 1, "egg", 1),
            10, 10, 10, 10,
            "cookie",
            true, 300),

    HASH_BROWNS(
            Map.of("potato", 1, "oil", 1),
            10, 10, 10, 10,
            "hash browns",
            true, 50),

    PANCAKES(
            Map.of("wheat flour", 1, "egg", 1),
            10, 10, 2, 10,
            "pancakes",
            true, 100),

    FRUIT_SALAD(
            Map.of("blueberry", 1, "melon", 1, "apricot", 1),
            10, 10, 10, 10,
            "fruit salad",
            true, 100),

    RED_PLATE(
            Map.of("red cabbage", 1, "radish", 1),
            10, 10, 10, 10,
            "red plate",
            true, 100),

    BREAD(
            Map.of("wheat flour", 1),
            10, 10, 10, 10,
            "bread",
            true, 100),

    SALMON_DINNER(
            Map.of("salmon", 1, "amaranth", 1, "kale", 1),
            10, 10, 10, 10,
            "salmon dinner",
            true, 0),

    VEGETABLE_MEDLEY(
            Map.of("tomato", 1, "beet", 1),
            10, 10, 2, 10,
            "vegetable medley",
            true, 0),

    FARMERS_LUNCH(
            Map.of("omelet", 1, "parsnip", 1),
            10, 1, 10, 10,
            "farmer's lunch",
            true, 0),

    SURVIVAL_BURGER(
            Map.of("bread", 1, "carrot", 1, "eggplant", 1),
            10, 10, 3, 10,
            "survival burger",
            true, 0),

    DISH_O_THE_SEA(
            Map.of("sardine", 2, "hash browns", 1),
            10, 10, 10, 2,
            "dish o' the sea",
            true, 0),

    SEAFOAM_PUDDING(
            Map.of("flounder", 1, "midnight carp", 1),
            10, 10, 10, 3,
            "seafoam pudding",
            true, 0),

    MINERS_TREAT(
            Map.of("carrot", 2, "sugar", 1, "milk", 1),
            1, 10, 10, 10,
            "miner's treat",
            true, 0);

    private final Map<String, Integer> ingredients;
    private final int miningRequiredLevel;
    private final int farmingRequiredLevel;
    private final int foragingRequiredLevel;
    private final int fishingRequiredLevel;
    private final String result;
    private final boolean isCooking;
    private final int shopPrice;

    Recipe(Map<String, Integer> ingredients, int miningRequiredLevel,
           int farmingRequiredLevel, int foragingRequiredLevel, int fishingRequiredLevel,
           String result, boolean isCooking, int shopPrice) {
        this.ingredients = ingredients;
        this.miningRequiredLevel = miningRequiredLevel;
        this.farmingRequiredLevel = farmingRequiredLevel;
        this.foragingRequiredLevel = foragingRequiredLevel;
        this.fishingRequiredLevel = fishingRequiredLevel;
        this.result = result;
        this.isCooking = isCooking;
        this.shopPrice = shopPrice;
    }

    public static Optional<Recipe> getByName(String name) {
        return Arrays.stream(values())
                .filter(r -> r.name().equalsIgnoreCase(name) || r.getResult().equalsIgnoreCase(name))
                .findFirst();
    }

    public Map<String, Integer> getIngredients() {return ingredients;}

    public int getMiningRequiredLevel() {return miningRequiredLevel;}

    public int getFarmingRequiredLevel() {return farmingRequiredLevel;}

    public int getForagingRequiredLevel() {return foragingRequiredLevel;}

    public int getFishingRequiredLevel() {return fishingRequiredLevel;}

    public String getResult() {return result;}

    public boolean isCooking() {return isCooking;}

    public int getShopPrice() {return shopPrice;}

    public String getInfo() {
        StringBuilder info = new StringBuilder();

        // نام آیتم نتیجه
        info.append("Item: ").append(result).append("\n\n");

        // مواد مورد نیاز
        info.append("Ingredients:\n");
        for (Map.Entry<String, Integer> entry : ingredients.entrySet()) {
            info.append("- ").append(entry.getKey())
                .append(" x").append(entry.getValue())
                .append("\n");
        }

        return info.toString();
    }
}
