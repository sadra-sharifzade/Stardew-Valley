package com.stardewValley.models.livingThing;

import com.stardewValley.models.App;
import com.stardewValley.models.Player;
import com.stardewValley.models.Updatable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum NPC implements Updatable {
    SEBASTIAN("Sebastian", "Blacksmith", 48, 56, List.of("wool", "pumpkin pie", "pizza"),
              generateSebastianDialogs(), generateSebastianRequests(), 20),

    ABIGAIL("Abigail", "Fisher", 38, 9, List.of("stone", "iron ore", "coffee"),
            generateAbigailDialogs(), generateAbigailRequests(), 30),
    HARVEY("Harvey", "Carpenter", 14, 49, List.of("coffee", "pickles", "wine"),
           generateHarveyDialogs(), generateHarveyRequests(), 40),

    LEAH("Leah", "Joja Mart Seller", 85, 45, List.of("salad", "wine", "grape"),
         generateLeahDialogs(), generateLeahRequests(), 50),
    ROBIN("Robin", "Seller", 49, 86, List.of("wood", "iron bar", "spaghetti"),
          generateRobinDialogs(), generateRobinRequests(), 60);

    private final String name;
    private final String job;
    private final int x, y;
    private final ArrayList<String> dialogs;
    private final List<String> favorites;
    private final HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> requestsAndRewards;
    private int daysToThirdQuest;

    NPC(String name, String job, int x, int y,
        List<String> favorites,
        ArrayList<String> dialogs,
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> requestsAndRewards,
        int daysToThirdQuest) {
        this.name = name;
        this.job = job;
        this.x = x;
        this.y = y;
        this.favorites = favorites;
        this.dialogs = dialogs;
        this.requestsAndRewards = requestsAndRewards;
        this.daysToThirdQuest = daysToThirdQuest;
    }

    private static ArrayList<String> generateSebastianDialogs() {
        return new ArrayList<>(List.of(
                "Mornings are perfect for forging.",                  // Day
                "Evening’s a good time to close the shop and relax.",// Night
                "Spring always brings rusty old tools to fix.",       // Spring
                "My forge gets real cold in winter, but I manage.",   // Winter
                "Rain makes the metal hiss—kinda satisfying.",        // Rainy
                "A sunny day means more business!",                   // Sunny
                "You're becoming a regular here.",                    // Familiar
                "I trust you with my best work now."                  // Very familiar
        ));
    }


    private static HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> generateSebastianRequests() {
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> map = new HashMap<>();
        map.put("sebastian first quest", Map.entry(Map.entry("iron bar", 50), Map.entry("diamond", 2)));
        map.put("sebastian second quest", Map.entry(Map.entry("stone", 150), Map.entry("quartz", 50)));
        map.put("sebastian third quest", Map.entry(Map.entry("pumpkin pie", 1), Map.entry("money", 5000)));
        return map;
    }

    private static ArrayList<String> generateAbigailDialogs() {
        return new ArrayList<>(List.of(
                "The fish bite more in the morning.",                 // Day
                "Nights are peaceful by the river.",                  // Night
                "Spring rivers are full of life.",                    // Spring
                "Hard to fish with frozen lakes in winter.",          // Winter
                "Rain makes for good fishing weather.",               // Rainy
                "Clear skies, calm waters—perfect!",                  // Sunny
                "I’ve seen you around the rivers a lot.",             // Familiar
                "I saved a special lure just for you."                // Very familiar
        ));
    }


    private static HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> generateAbigailRequests() {
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> map = new HashMap<>();
        map.put("abigail first quest", Map.entry(Map.entry("gold bar", 1), Map.entry("friend", 1)));
        map.put("abigail second quest", Map.entry(Map.entry("pumpkin", 1), Map.entry("money", 500)));
        map.put("abigail third quest", Map.entry(Map.entry("wheat", 50), Map.entry("iridium sprinkler", 1)));
        return map;
    }


    private static ArrayList<String> generateLeahDialogs() {
        return new ArrayList<>(List.of(
                "Mornings are busy with deliveries.",                 // Day
                "I restock shelves before closing at night.",         // Night
                "I love how everything blooms in spring.",            // Spring
                "Winter sales are always slow.",                      // Winter
                "Rain keeps most folks indoors.",                     // Rainy
                "Sunny days bring more customers!",                   // Sunny
                "You're one of my favorite customers.",               // Familiar
                "You always get the best deals now."                  // Very familiar
        ));
    }


    private static HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> generateLeahRequests() {
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> map = new HashMap<>();
        map.put("leah first quest", Map.entry(Map.entry("wood", 10), Map.entry("money", 500)));
        map.put("leah second quest", Map.entry(Map.entry("salmon", 1), Map.entry("recipe", 1)));
        map.put("leah third quest", Map.entry(Map.entry("wood", 200), Map.entry("deluxe scarecrow", 3)));
        return map;
    }

    private static ArrayList<String> generateHarveyDialogs() {
        return new ArrayList<>(List.of(
                "Morning light’s best for measuring wood.",           // Day
                "I finish my plans in the evening.",                  // Night
                "Spring wood smells the best.",                       // Spring
                "I can barely feel my fingers building in winter.",   // Winter
                "Rain swells the wood—makes it tricky.",              // Rainy
                "Nice weather means faster progress on projects.",    // Sunny
                "I’ve built half the town with you.",                 // Familiar
                "I trust you with my rarest designs."                 // Very familiar
        ));
    }


    private static HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> generateHarveyRequests() {
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> map = new HashMap<>();
        map.put("harvey first quest", Map.entry(Map.entry("crop", 12), Map.entry("money", 750)));
        map.put("harvey second quest", Map.entry(Map.entry("salmon", 1), Map.entry("friend", 1)));
        map.put("harvey third quest", Map.entry(Map.entry("wine", 1), Map.entry("salad", 5)));
        return map;
    }

    private static ArrayList<String> generateRobinDialogs() {
        return new ArrayList<>(List.of(
                "People shop more in the morning rush.",              // Day
                "Night sales are more relaxed.",                      // Night
                "Spring is great for selling flower seeds.",          // Spring
                "Winter makes me focus on warmer items.",             // Winter
                "Rainy days keep the store quiet.",                   // Rainy
                "Sunny days bring crowds!",                           // Sunny
                "You've got an eye for quality.",                     // Familiar
                "I'll give you my best prices."                       // Very familiar
        ));
    }


    private static HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> generateRobinRequests() {
        HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> map = new HashMap<>();
        map.put("robin first quest", Map.entry(Map.entry("wood", 80), Map.entry("money", 1000)));
        map.put("robin second quest", Map.entry(Map.entry("iron bar", 10), Map.entry("bee house", 3)));
        map.put("robin third quest", Map.entry(Map.entry("wood", 1000), Map.entry("money", 25000)));
        return map;
    }


    public String getName() {return name;}

    public String getJob() {return job;}

    public int getX() {return x;}

    public int getY() {return y;}

    public List<String> getFavorites() {return favorites;}

    public String getDialog(int i) {return dialogs.get(i);}

    public HashMap<String, Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>>> getRequestsAndRewards() {return requestsAndRewards;}


    @Override
    public void update() {
        daysToThirdQuest--;
        if (daysToThirdQuest == 0) {
            for (Player player : App.getCurrentGame().getPlayers()) {
                player.getActiveQuests().add(name.toLowerCase() + " third quest");
            }
        }
    }
}
