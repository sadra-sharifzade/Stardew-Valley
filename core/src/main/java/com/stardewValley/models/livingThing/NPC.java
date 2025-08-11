package com.stardewValley.models.livingThing;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.client.controllers.PlayerController;
import com.stardewValley.models.Ground;
import com.stardewValley.models.Player;
import com.stardewValley.models.Tile;
import com.stardewValley.util.LocalLLMClient;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.controllers.PlayerController.getDirection;
import static com.stardewValley.client.views.GameView.batch;

public final class NPC {
    public static final NPC SEBASTIAN = new NPC("Sebastian", "Blacksmith", 48, 56,
                                                List.of("wool", "pumpkin pie", "pizza"), 20,44,31,66,69);
    public static final NPC ABIGAIL = new NPC("Abigail", "Fisher", 38, 9,
                                              List.of("stone", "iron ore", "coffee"), 30,38,42,77,32);
    public static final NPC HARVEY = new NPC("Harvey", "Carpenter", 14, 49,
                                             List.of("coffee", "pickles", "wine"), 40,38,58,57,50);
    public static final NPC LEAH = new NPC("Leah", "Joja Mart Seller", 85, 45,
                                           List.of("salad", "wine", "grape"), 50,58,73,34,30);
    public static final NPC ROBIN = new NPC("Robin", "Seller", 49, 86,
                                            List.of("wood", "iron bar", "spaghetti"), 60,76,69,57,12);
    private boolean hasMessage = false;
    private static HashMap<String,String> allQuests;

    private NPC(String name, String job, int x, int y,
                List<String> favorites, int daysToThirdQuest,int workX, int workY,int etcX, int etcY) {
        this.name = name;
        this.job = job;
        this.x = x;
        this.y = y;
        homeX = x;
        homeY = y;
        this.workX = workX;
        this.workY = workY;
        this.etcX = etcX;
        this.etcY = etcY;
        this.favorites = favorites;
        this.daysToThirdQuest = daysToThirdQuest;
        this.quests = generateQuests();
    }

    private final String name;
    private final String job;
    private final int homeX,homeY,workX,workY,etcX,etcY;
    private int x, y;
    private final List<String> favorites;
    private final Map<String, Quest> quests;
    private final int daysToThirdQuest;
    private float walkingTime = 0;
    private transient Sprite sprite;
    private transient Animation<TextureRegion> animationWalkUp;
    private transient Animation<TextureRegion> animationWalkDown;
    private transient Animation<TextureRegion> animationWalkRight;
    private transient Animation<TextureRegion> animationWalkLeft;
    private List<int[]> destinationPath = new ArrayList<>();
    private int lastDirection = 8;
    private float messageTime = 0;
    private transient TextureRegion exclamationMark;

    public static NPC getByName(String npc) {
        for (NPC n : NPC.values()) {
            if (n.getName().equals(npc)) {
                return n;
            }
        }
        return null;
    }

    public static String getQuestStatus(String quest) {
        return allQuests.get(quest);
    }

    public static Quest getQuest(String quest) {
        for (NPC n : NPC.values()) {
            if (n.quests.containsKey(quest)) {
                return n.quests.get(quest);
            }
        }
        return null;
    }

    public static void endQuest(String quest,String username) {
        allQuests.put(quest,username);
    }

    public static String getQuestDescription(String quest) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("Requirements: ");
        stringBuilder.append(getQuest(quest).getRequirement());
        stringBuilder.append("\nRewards: ");
        stringBuilder.append(getQuest(quest).getReward());
        return stringBuilder.toString();
    }

    public Sprite getSprite() {
        if (sprite == null) {
            walkingTime = 0;
            sprite = new Sprite(getAnimationKeyFrame(8));
            sprite.setY(y*TILE_SIZE);
            sprite.setX(x*TILE_SIZE);
            sprite.setSize(TILE_SIZE, TILE_SIZE * 1.5f);
        }
        return sprite;
    }
    public TextureRegion getAnimationKeyFrame(int direction) {
        if (animationWalkUp == null) {
            animationWalkUp = GameAssetManager.getInstance().getNPCAnimation(name,"walkUp");
            animationWalkDown = GameAssetManager.getInstance().getNPCAnimation(name,"walkDown");
            animationWalkRight = GameAssetManager.getInstance().getNPCAnimation(name,"walkRight");
            animationWalkLeft = GameAssetManager.getInstance().getNPCAnimation(name,"walkLeft");
        }
        switch (direction) {
            case 2:
                return animationWalkUp.getKeyFrame(walkingTime, true);
            case 4:
                return animationWalkLeft.getKeyFrame(walkingTime, true);
            case 6:
                return animationWalkRight.getKeyFrame(walkingTime, true);
            default:
                return animationWalkDown.getKeyFrame(walkingTime, true);
        }
    }

    public static NPC[] values() {
        return new NPC[]{SEBASTIAN, ABIGAIL, HARVEY, LEAH, ROBIN};
    }

    public String getDynamicResponse(String time,String season,String weather,int friendshipLevel) {
        String prompt = String.format(
            "You are %s, a %s in a farming game. " +
                "It's %s (in 24 format) in a day in %s, weather is %s. " +
                "The player's friendship level with you is %d/100. " +
                "Generate a short 1-sentence response in character. and don't explain the situation, and use no quotation and unprintable character in terminal (like \\n)."+
                "emphasize on the weather and season and friendship score more than job",
            name, job, time,season, weather, friendshipLevel);

        try {
            String aiResponse = LocalLLMClient.getAIResponse(prompt);
            return "\"" + aiResponse + "\"";
        } catch (IOException e) {
            return "\"Hello there!\" (Error: " + e.getMessage() + ")";
        }
    }

    @Override
    public String toString() {
        return name;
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
                    new QuestThing("gold bar", 10)));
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
                    new QuestThing("iridium rod", 1)));
                quests.put("leah third quest", new Quest(
                    new QuestThing("wood", 200),
                    new QuestThing("deluxe scarecrow", 3)));
                break;
            case "harvey":
                quests.put("harvey first quest", new Quest(
                    new QuestThing("blue jazz", 12),
                    new QuestThing("money", 750)));
                quests.put("harvey second quest", new Quest(
                    new QuestThing("salmon", 1),
                    new QuestThing("iron bar", 1000)));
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
        if (allQuests == null) {
            allQuests = new HashMap<>();
        }
        for (String questName : quests.keySet()) {
            allQuests.put(questName,"");
        }
        return quests;
    }

    public String getName() { return name; }
    public String getJob() { return job; }
    public int getX() { return x; }
    public int getY() { return y; }
    public List<String> getFavorites() { return favorites; }
    public Map<String, Quest> getQuests() { return quests; }
    public int getDaysToThirdQuest() { return daysToThirdQuest; }

    public List<int[]> getDestinationPath() {return destinationPath;}

    public void setDestinationPath(List<int[]> destinationPath) {this.destinationPath = destinationPath;}

    public int getHomeX() {return homeX;}

    public int getHomeY() {return homeY;}

    public int getWorkX() {return workX;}

    public int getWorkY() {return workY;}

    public int getEtcX() {return etcX;}

    public int getEtcY() {return etcY;}



    public void update(float delta) {
        float speed = 200 * delta;
        float dx = speed, dy = speed;
        if(!hasMessage) messageTime += delta;
        if (!destinationPath.isEmpty()) {
            walkingTime += delta;
            int[] nextDestination = destinationPath.get(0);
            if (nextDestination[0]==x && nextDestination[1]==y) {
                destinationPath.remove(0);
                if (!destinationPath.isEmpty()) nextDestination = destinationPath.get(0);
            }
            dx *= nextDestination[0] - x;
            dy *= nextDestination[1] - y;
            setFloatX(sprite.getX() + dx);
            setFloatY(sprite.getY() + dy);
            lastDirection = PlayerController.getDirection(dx, dy);
            sprite.setRegion(getAnimationKeyFrame(lastDirection));
        } else{
            walkingTime = 0;
            sprite.setRegion(getAnimationKeyFrame(8));
        }
        if (messageTime>20){
            messageTime = 0;
            hasMessage = true;
        }
    }
    public void draw(){
        getSprite().draw(batch);
        if (hasMessage){
            float markX = sprite.getX() + sprite.getWidth();
            float markY = sprite.getY() + sprite.getHeight();
            batch.draw(getExclamationMark(), markX-16, markY-16,32,32);
        }
    }

    private TextureRegion getExclamationMark() {
        if (exclamationMark == null) {
            exclamationMark = new TextureRegion(new Texture(Gdx.files.internal("./assets/textures/exclamationMark.png")));
        }
        return exclamationMark;
    }

    public void setY(int y) {
        this.y = y;
        if (sprite != null) sprite.setY(y * TILE_SIZE);
    }

    public void setX(int x) {
        this.x = x;
        if (sprite != null) sprite.setX(x * TILE_SIZE);
    }

    public void setFloatX(float x) {
        int destX = MathUtils.clamp(Math.round(x / TILE_SIZE), 0, 99);
        Tile tile = ClientGameController.game.getGameMap().getTile(destX, y);
        if (tile != null && !tile.getGround().equals(
            Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) && tile.getGameObject().getName().equals("empty")) {
            this.x = destX;
            if (sprite != null) sprite.setX(MathUtils.clamp(x, 0, 99 * TILE_SIZE));
        }
    }

    public void setFloatY(float y) {
        int destY = MathUtils.clamp(Math.round(y / TILE_SIZE), 0, 99);
        Tile tile = ClientGameController.game.getGameMap().getTile(x,destY);
        if (tile != null && !tile.getGround().equals(Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) && tile.getGameObject().getName().equals("empty")) {
            this.y = destY;
            if (sprite != null) sprite.setY(MathUtils.clamp(y, 0, 99 * TILE_SIZE));
        }
    }

    public void setHasMessage(boolean hasMessage) {this.hasMessage = hasMessage;}

    public boolean touched(float touchedX, float touchedY) {
        return sprite.getX() < touchedX && sprite.getY() < touchedY &&
            touchedX < sprite.getX() + sprite.getWidth() + 32 && touchedY < sprite.getHeight() + sprite.getY() + 32;
    }

    public boolean hasMessage() {return hasMessage;}
}

