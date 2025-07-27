package com.stardewValley.models.livingThing;
import com.stardewValley.util.LocalLLMClient;
import java.io.IOException;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

public final class NPC {
    public static final NPC SEBASTIAN = new NPC("Sebastian", "Blacksmith", 48, 56,
                                                List.of("wool", "pumpkin pie", "pizza"), 20);
    public static final NPC ABIGAIL = new NPC("Abigail", "Fisher", 38, 9,
                                              List.of("stone", "iron ore", "coffee"), 30);
    public static final NPC HARVEY = new NPC("Harvey", "Carpenter", 14, 49,
                                             List.of("coffee", "pickles", "wine"), 40);
    public static final NPC LEAH = new NPC("Leah", "Joja Mart Seller", 85, 45,
                                           List.of("salad", "wine", "grape"), 50);
    public static final NPC ROBIN = new NPC("Robin", "Seller", 49, 86,
                                            List.of("wood", "iron bar", "spaghetti"), 60);

    private NPC(String name, String job, int x, int y,
                List<String> favorites, int daysToThirdQuest) {
        this.name = name;
        this.job = job;
        this.x = x;
        this.y = y;
        this.favorites = favorites;
        this.daysToThirdQuest = daysToThirdQuest;
        this.quests = generateQuests();
    }

    private final String name;
    private final String job;
    private final int x, y;
    private final List<String> favorites;
    private final Map<String, Quest> quests;
    private final int daysToThirdQuest;

    public static NPC[] values() {
        return new NPC[]{SEBASTIAN, ABIGAIL, HARVEY, LEAH, ROBIN};
    }

    public String getDynamicResponse(Context context) {
        String prompt = String.format(
            "You are %s, a %s in a farming game. " +
                "It's %s in %s, weather is %s. " +
                "The player's friendship level with you is %d/100. " +
                "Generate a short 1-sentence response in character.",
            name, job, context.getTimeOfDay(), context.getSeason(),
            context.getWeather(), context.getFriendshipLevel());

        try {
            String aiResponse = LocalLLMClient.getAIResponse(prompt);
            return name + ": \"" + aiResponse + "\"";
        } catch (IOException e) {
            return name + ": \"Hello there!\" (Error: " + e.getMessage() + ")";
        }
    }

    private Map<String, Quest> generateQuests() {
        Map<String, Quest> quests = new HashMap<>();

        switch (this.name.toLowerCase()) {
            case "sebastian":
                quests.put("sebastian first quest", new Quest(
                    new QuestThing("iron bar", 50),
                    new QuestThing("diamond", 2)));
                quests.put("sebastian second quest", new Quest(
                    new QuestThing("stone", 150),
                    new QuestThing("quartz", 50)));
                quests.put("sebastian third quest", new Quest(
                    new QuestThing("pumpkin pie", 1),
                    new QuestThing("money", 5000)));
                break;
            case "abigail":
                quests.put("abigail first quest", new Quest(
                    new QuestThing("gold bar", 1),
                    new QuestThing("friend", 1)));
                quests.put("abigail second quest", new Quest(
                    new QuestThing("pumpkin", 1),
                    new QuestThing("money", 500)));
                quests.put("abigail third quest", new Quest(
                    new QuestThing("wheat", 50),
                    new QuestThing("iridium sprinkler", 1)));
                break;
            case "leah":
                quests.put("leah first quest", new Quest(
                    new QuestThing("wood", 10),
                    new QuestThing("money", 500)));
                quests.put("leah second quest", new Quest(
                    new QuestThing("salmon", 1),
                    new QuestThing("recipe", 1)));
                quests.put("leah third quest", new Quest(
                    new QuestThing("wood", 200),
                    new QuestThing("deluxe scarecrow", 3)));
                break;
            case "harvey":
                quests.put("harvey first quest", new Quest(
                    new QuestThing("crop", 12),
                    new QuestThing("money", 750)));
                quests.put("harvey second quest", new Quest(
                    new QuestThing("salmon", 1),
                    new QuestThing("friend", 1)));
                quests.put("harvey third quest", new Quest(
                    new QuestThing("wine", 1),
                    new QuestThing("salad", 5)));
                break;
            case "robin":
                quests.put("robin first quest", new Quest(
                    new QuestThing("wood", 80),
                    new QuestThing("money", 1000)));
                quests.put("robin second quest", new Quest(
                    new QuestThing("iron bar", 10),
                    new QuestThing("bee house", 3)));
                quests.put("robin third quest", new Quest(
                    new QuestThing("wood", 1000),
                    new QuestThing("money", 25000)));
                break;
        }
        return quests;
    }

    // Getters
    public String getName() { return name; }
    public String getJob() { return job; }
    public int getX() { return x; }
    public int getY() { return y; }
    public List<String> getFavorites() { return favorites; }
    public Map<String, Quest> getQuests() { return quests; }
    public int getDaysToThirdQuest() { return daysToThirdQuest; }
}
class Context {
    private String timeOfDay;
    private String season;
    private int friendshipLevel;
    private String weather;

    public Context(String timeOfDay, String season, int friendshipLevel, String weather) {
        this.timeOfDay = timeOfDay;
        this.season = season;
        this.friendshipLevel = friendshipLevel;
        this.weather = weather;
    }

    // Getters
    public String getTimeOfDay() { return timeOfDay; }
    public String getSeason() { return season; }
    public int getFriendshipLevel() { return friendshipLevel; }
    public String getWeather() { return weather; }
}
