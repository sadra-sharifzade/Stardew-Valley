package com.stardewValley.models;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.livingThing.Animal;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.tools.Inventory;
import com.stardewValley.models.tools.TrashCan;

import java.util.*;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;
import static com.stardewValley.client.controllers.PlayerController.getDirection;
import static com.stardewValley.client.views.GameView.batch;

public class Player {
    private String username;
    private int userID;
    private String nickname;
    private boolean isMale;
    private final HashMap<Animal, Integer> animalFriendships = new HashMap<>();
    private final HashMap<Player, Integer> friendshipWithOtherUsers = new HashMap<>();
    private final HashMap<Player, String> talkHistory = new HashMap<>();
    private final HashMap<Player, ArrayList<Gift>> receivedGifts = new HashMap<>();
    private final HashMap<Player, ArrayList<Gift>> gaveGifts = new HashMap<>();
    private final HashMap<Player, ArrayList<Trade>> tradesHistory = new HashMap<>();
    private final HashMap<Player, ArrayList<Trade>> activeTrades = new HashMap<>();
    private final HashMap<GameObject, Integer> refrigerator = new HashMap<>();
    private final HashMap<Player, String> pendingMarriageRequests = new HashMap<>();
    private final HashSet<Player> sentFlowers = new HashSet<>();
    private final HashMap<String, Integer> npcFriendships = new HashMap<>();
    private final HashMap<String, Integer> npcFriendshipCoefficient = new HashMap<>();
    private final HashMap<String, Boolean> npcGiveGift = new HashMap<>();
    private final ArrayList<String> activeQuests = new ArrayList<>();
    private final ArrayList<String> acceptedQuests = new ArrayList<>();
    private final HashSet<Recipe> gainedCraftingRecipes;
    private final HashSet<Recipe> gainedCookingRecipes;
    private GameObject currentItem;
    private float energy = 200f;
    private int turnEnergy = 0;
    private boolean unlimitedEnergy = false;
    private int currentGameId = 0;
    private boolean isAgreedToDelete;
    private int x;
    private int y;
    private Farm farm;
    private Inventory inventory = new Inventory();
    private TrashCan trashCan = new TrashCan();
    private int farmExperience;
    private int mineExperience;
    private int natureExperience;
    private int fishingExperience;
    private int money = 1000;
    private boolean hasMessage;
    private boolean hasGift;
    private boolean hasTrade;
    private boolean hasMarriageRequest;
    private boolean hasFlower;
    private boolean isAskedForMarriage;
    private Player spouse;
    private long halfEnergyUntil = 0;
    private boolean isPassedOut;
    private boolean upgradedToolToday = false;
    private boolean isWalking;
    private transient Sprite sprite;
    private transient Animation<TextureRegion> animationWalkUp;
    private transient Animation<TextureRegion> animationWalkDown;
    private transient Animation<TextureRegion> animationWalkRight;
    private transient Animation<TextureRegion> animationWalkLeft;
    private transient float walkingTime = 0;
    private int lastDirection = 0;
    private int connectionId;
    private boolean isCurrent;
    private Game game;
    private boolean needToGoHome = false;
    private HashMap<String,String> chats = new HashMap<>();
    public void addToChat(String username, String message,boolean you) {
        if (you) chats.put(username, chats.getOrDefault(username,"")+"\nYou: "+message);
        else chats.put(username, chats.getOrDefault(username,"")+"\n"+username+": "+message);
    }
    private transient boolean isEating = false;
    private transient float eatTimer = 0f;
    private transient GameObject currentFood = null;
    private final float EAT_DURATION = 1f;
    private boolean isWatering = false;
    private float wateringTime = 0;
    private boolean showNearbyFreeTiles = false;

    public boolean isShowNearbyFreeTiles() {return showNearbyFreeTiles;}

    public void setShowNearbyFreeTiles(boolean showNearbyFreeTiles) {this.showNearbyFreeTiles = showNearbyFreeTiles;}

    public void startEating(GameObject food) {
        if (isEating) return;

        this.currentFood = food;
        this.isEating = true;
        this.eatTimer = EAT_DURATION;

        increaseEnergy(food.getEnergy());

        this.inventory.removeFromInventory(food.getName(), 1);
    }

    private float passedOutRotation = 0f; // میزان چرخش فعلی (0 تا 90 درجه)
    private float rotationProgress = 0f; // پیشرفت انیمیشن (0 تا 1)
    private boolean isRotatingToPassedOut = false; // آیا در حال چرخش به حالت غش است؟

    public boolean needToGoHome() {return needToGoHome;}
    public void addAcceptedQuest(String quest) {acceptedQuests.add(quest);}
    public boolean hasAcceptedQuests(String quest) {return acceptedQuests.contains(quest);}
    public void setNeedToGoHome(boolean needToGoHome) {this.needToGoHome = needToGoHome;}

    public HashMap<String, String> getChats() {return chats;}

    public int getUserID() {return userID;}

    public Player(User user, int connectionId) {
        this.username = user.getUsername();
        this.nickname = user.getNickName();
        this.userID = user.getId();
        this.isMale = user.isMale();
        this.connectionId = connectionId;
        for (NPC npc : NPC.values()) {
            npcFriendships.put(npc.getName(), 0);
            npcFriendshipCoefficient.put(npc.getName(), 1);
            activeQuests.add(npc.getName().toLowerCase() + " first quest");
            npcGiveGift.put(npc.getName(), false);
        }

        inventory.addToInventory("hoe", 1);
        inventory.addToInventory("pickaxe", 1);
        inventory.addToInventory("axe", 1);
        inventory.addToInventory("watering can", 1);
        inventory.addToInventory("scythe", 1);
        inventory.addToInventory("mixed seeds",5);
        inventory.addToInventory("copper ore",50);
        inventory.addToInventory("keg",50);
        inventory.addToInventory("honey",50);
        inventory.addToInventory("furnace",50);
        inventory.addToInventory("coal",50);
        money = 2000;
        this.gainedCookingRecipes = new HashSet<>();
        this.gainedCraftingRecipes = new HashSet<>();
        gainedCraftingRecipes.add(Recipe.MAYONNAISE_MACHINE);
        gainedCraftingRecipes.add(Recipe.SCARECROW);
        gainedCraftingRecipes.add(Recipe.FURNACE);
        gainedCookingRecipes.add(Recipe.FRIED_EGG);
        gainedCookingRecipes.add(Recipe.BAKED_FISH);
        gainedCookingRecipes.add(Recipe.SALAD);
    }

    public void setCurrent(boolean current) {isCurrent = current;}

    public int getConnectionId() {return connectionId;}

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

    public Game getGame() {return game;}

    public void setGame(Game game) {this.game = game;}

    public String getNickname() {return nickname;}

    public boolean isMale() {return isMale;}

    public String getUsername() {return username;}


    public Set<Recipe> getGainedCraftingRecipes() {
        return gainedCraftingRecipes;
    }

    public Set<Recipe> getGainedCookingRecipes() {
        return gainedCookingRecipes;
    }

    public HashMap<String, Boolean> getNpcGiveGift() {return npcGiveGift;}

    public void addToRefrigerator(GameObject gameObject, int amount) {
        for (GameObject gameObjects : refrigerator.keySet()) {
            if (gameObjects.getName().equals(gameObject.getName())) {
                int currentQuantity = refrigerator.get(gameObjects);
                refrigerator.put(gameObject, currentQuantity + amount);
                return;
            }
        }
        refrigerator.put(gameObject, amount);
    }

    public Map.Entry<GameObject, Integer> getFromRefrigerator(String objectName) {
        for (GameObject gameObjects : refrigerator.keySet()) {
            if (gameObjects.getName().equals(objectName)) {
                return Map.entry(gameObjects, refrigerator.get(gameObjects));
            }
        }
        return null;
    }

    public boolean getIsPassedOut() {
        return isPassedOut;
    }

    public void setIsPassedOut(boolean passedOut) {
        if (this.isPassedOut != passedOut) {
            this.isPassedOut = passedOut;
            this.isRotatingToPassedOut = passedOut;
            this.rotationProgress = 0f; // ریست پیشرفت انیمیشن
        }
    }

    public void addAnimal(Animal animal) {
        animalFriendships.put(animal, 0);
    }

    public void increaseAnimalFriendship(Animal animal, int amount) {
        animalFriendships.put(animal, Math.min(animalFriendships.get(animal) + amount, 1000));
    }

    public void showTrade() {}

    public void afterLoad() {
        lastDirection = -1;
    }

    public void increaseNPCFriendship(NPC npc, int amount) {
        int level = npcFriendships.get(npc.getName()) / 200;
        npcFriendships.put(npc.getName(), Math.min(799, npcFriendships.get(npc.getName()) + amount));
        int level2 = npcFriendships.get(npc.getName()) / 200;
        if (level != level2) {
            switch (level2) {
                case 3:
                    npcGiveGift.put(npc.getName(), true);
                case 2:
                    npcFriendshipCoefficient.put(npc.getName(), 2);
                    break;
                case 1:
                    activeQuests.add(npc.getName().toLowerCase() + " second quest");
            }
        }
    }

    public int getNpcCoefficient(NPC npc) {
        return npcFriendshipCoefficient.get(npc.getName());
    }

    public Tile getTile(int direction) {
        /* 1 2 3
           4 5 6
           7 8 9
         */
        int[] dx = {-1, 0, 1, -1, 0, 1, -1, 0, 1};
        int[] dy = {-1, -1, -1, 0, 0, 0, 1, 1, 1};
        GameMap gameMap = ClientGameController.game.getGameMap();
        return gameMap.getTile((int) x + dx[direction - 1], (int) y + dy[direction - 1]);
    }

    public GameObject getCurrentItem() {
        return currentItem;
    }

    public void setCurrentItem(GameObject currentItem) {
        this.currentItem = currentItem;
    }

    public HashMap<Animal, Integer> getAnimalFriendships() {return animalFriendships;}

    public HashMap<Player, Integer> getFriendshipWithOtherUsers() {return friendshipWithOtherUsers;}

    public HashMap<Player, String> getTalkHistory() {return talkHistory;}

    public HashMap<Player, ArrayList<Gift>> getReceivedGifts() {return receivedGifts;}

    public HashMap<Player, ArrayList<Gift>> getGaveGifts() {return gaveGifts;}

    public HashMap<Player, ArrayList<Trade>> getTradesHistory() {return tradesHistory;}

    public int getCurrentGameId() {
        return currentGameId;
    }

    public void setCurrentGameId(int currentGameId) {
        this.currentGameId = currentGameId;
    }

    public HashMap<Player, ArrayList<Trade>> getActiveTrades() {return activeTrades;}

    public HashMap<String, Integer> getNpcFriendships() {return npcFriendships;}

    public ArrayList<String> getActiveQuests() {return activeQuests;}


    public float getEnergy() {return energy;}

    public void setEnergy(float energy) {
        this.energy = energy;
        if(energy <= 0) {
            setIsPassedOut(true);
            return;
        }
        setIsPassedOut(false);
    }

    public void cheatSetEnergy(int energy) {
        this.energy = energy;
    }

    public boolean increaseEnergy(float amount) {
        if (unlimitedEnergy) {return true;}
        this.energy += amount;
        if (this.energy > 200) {
            this.energy = 200;
        }

        if(energy <= 2) {
            energy = 2;
            setIsPassedOut(true);
            return true;
        }
        setIsPassedOut(false);
        return true;
    }

    public void setUnlimitedEnergy() {
        this.unlimitedEnergy = true;
    }

    public boolean hasEnoughEnergy(int energyNeeded) {
        return unlimitedEnergy || energy >= energyNeeded;
    }

    public boolean isUnlimitedEnergy() {
        return unlimitedEnergy;
    }


    public Building getCurrentBuilding() {
        if (ClientGameController.game.getGameMap().getTile((int) x, (int) y).getArea() instanceof Building) {
            return (Building) ClientGameController.game.getGameMap().getTile((int) x, (int) y).getArea();
        }
        return null;
    }


    public Farm getFarm() {return farm;}

    public void setFarm(Farm farm) {this.farm = farm;}

    public Inventory getInventory() {return inventory;}

    public void setInventory(Inventory inventory) {this.inventory = inventory;}

    public int getFarmExperience() {return farmExperience;}

    public void setFarmExperience(int farmExperience) {this.farmExperience = farmExperience;}

    public int getMineExperience() {return mineExperience;}

    public void setMineExperience(int mineExperience) {this.mineExperience = mineExperience;}

    public int getNatureExperience() {return natureExperience;}

    public void setNatureExperience(int natureExperience) {this.natureExperience = natureExperience;}

    public int getFarmLevel() {
        return (farmExperience - 50) / 100;
    }

    public int getMineLevel() {
        return (mineExperience - 50) / 100;
    }

    public int getNatureLevel() {
        return (natureExperience - 50) / 100;
    }

    public int getFishingLevel() {
        return (fishingExperience - 50) / 100;
    }

    public void increaseFishingExperience(int amount) {
        int level1 = getFishingLevel();
        fishingExperience += amount;
        int level2 = getFishingLevel();
        if (level1 != level2) {
            for (Recipe recipe : Recipe.values()) {
                if (level2 >= recipe.getFishingRequiredLevel()) {
                    if (recipe.isCooking()) gainedCookingRecipes.add(recipe);
                    else gainedCraftingRecipes.add(recipe);
                }
            }
        }
    }

    public void increaseMiningExperience(int amount) {
        int level1 = getMineLevel();
        mineExperience += amount;
        int level2 = getMineLevel();
        if (level1 != level2) {
            for (Recipe recipe : Recipe.values()) {
                if (level2 >= recipe.getMiningRequiredLevel()) {
                    if (recipe.isCooking()) gainedCookingRecipes.add(recipe);
                    else gainedCraftingRecipes.add(recipe);
                }
            }
        }
    }

    public void increaseFarmExperience(int amount) {
        int level1 = getFarmLevel();
        farmExperience += amount;
        int level2 = getFarmLevel();
        if (level1 != level2) {
            for (Recipe recipe : Recipe.values()) {
                if (level2 >= recipe.getFarmingRequiredLevel()) {
                    if (recipe.isCooking()) gainedCookingRecipes.add(recipe);
                    else gainedCraftingRecipes.add(recipe);
                }
            }
        }
    }

    public void increaseForagingExperience(int amount) {
        int level1 = getNatureLevel();
        natureExperience += amount;
        int level2 = getNatureLevel();
        if (level1 != level2) {
            for (Recipe recipe : Recipe.values()) {
                if (level2 >= recipe.getForagingRequiredLevel()) {
                    if (recipe.isCooking()) gainedCookingRecipes.add(recipe);
                    else gainedCraftingRecipes.add(recipe);
                }
            }
        }
    }


    public int getFishingExperience() {return fishingExperience;}


    public void setFishingExperience(int fishingExperience) {this.fishingExperience = fishingExperience;}

    public int getMoney() {return money;}

    public void setMoney(int money) {
        this.money = money;
        GameClient.send("updateMoney", money);
    }

    public void setMoney1(int money) {
        this.money = money;
    }

    public boolean isAskedForMarriage() {return isAskedForMarriage;}

    public void setAskedForMarriage(boolean askedForMarriage) {isAskedForMarriage = askedForMarriage;}

    public void setConnectionId(int connectionId) {this.connectionId = connectionId;}

    public int getY() {return y;}

    public void setY(int y) {
        this.y = y;
        if (sprite != null) sprite.setY(y * TILE_SIZE);
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
        if (sprite != null) sprite.setX(x * TILE_SIZE);
    }

    public void setFloatX(float x) {
        int destX = MathUtils.clamp(Math.round(x / TILE_SIZE), 0, 99);
        Tile tile = game.getGameMap().getTile(destX,y);
        if (tile != null && !tile.getGround().equals(Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) && tile.getGameObject().getName().equals("empty")) {
            if (this.x!=destX) increaseEnergy(-0.05f);
            this.x = destX;
            if (sprite != null) sprite.setX(MathUtils.clamp(x, 0, 99 * TILE_SIZE));
        }
    }

    public void setFloatY(float y) {
        int destY = MathUtils.clamp(Math.round(y / TILE_SIZE), 0, 99);
        Tile tile = game.getGameMap().getTile(x,destY);
        if (tile != null && !tile.getGround().equals(Ground.WATER) && !tile.getGround().equals(Ground.MOSAIC) && tile.getGameObject().getName().equals("empty")) {
            if (this.y!=destY) increaseEnergy(-0.05f);
            this.y = destY;
            if (sprite != null) sprite.setY(MathUtils.clamp(y, 0, 99 * TILE_SIZE));
        }
    }

    public float getFloatX() {
        return sprite == null ? 0 : sprite.getX();
    }

    public float getFloatY() {
        return sprite == null ? 0 : sprite.getY();
    }

    public boolean isAgreedToDelete() {return isAgreedToDelete;}

    public void setAgreedToDelete(boolean agreedToDelete) {isAgreedToDelete = agreedToDelete;}

    public boolean hasUpgradedToolToday() {
        return upgradedToolToday;
    }

    public void setUpgradedToolToday(boolean upgraded) {
        this.upgradedToolToday = upgraded;
    }

    public String getCurrentBuildingName() {
        if (getCurrentBuilding() == null) return "";
        return getCurrentBuilding().getName();
    }

    public boolean isNearby(Player other) {
        return !(Math.abs(x - other.x) > 1 || Math.abs(y - other.y) > 1);
    }

    public boolean isHasMessage() {
        return hasMessage;
    }

    public void setHasMessage(boolean hasMessage) {
        this.hasMessage = hasMessage;
    }

    public boolean isHasGift() {
        return hasGift;
    }

    public void setHasGift(boolean hasGift) {
        this.hasGift = hasGift;
    }

    public boolean isHasTrade() {
        return hasTrade;
    }

    public void setHasTrade(boolean hasTrade) {
        this.hasTrade = hasTrade;
    }

    public Player getSpouse() {return spouse;}

    public void setSpouse(Player spouse) {this.spouse = spouse;}

    public void setPendingMarriageRequest(Player sender, String ringName) {
        pendingMarriageRequests.put(sender, ringName);
    }

    public HashMap<GameObject, Integer> getRefrigerator() {
        return refrigerator;
    }

    public String getPendingMarriageRequest(Player sender) {
        return pendingMarriageRequests.get(sender);
    }

    public void clearMarriageRequest(Player sender) {
        pendingMarriageRequests.remove(sender);
    }

    public void setHalfEnergyUntil(long timestamp) {
        this.halfEnergyUntil = timestamp;
    }

    public boolean isHalfEnergyActive() {
        return System.currentTimeMillis() < halfEnergyUntil;
    }

    public boolean isHasMarriageRequest() {
        return hasMarriageRequest;
    }

    public void setHasMarriageRequest(boolean hasMarriageRequest) {
        this.hasMarriageRequest = hasMarriageRequest;
    }

    public Set<Player> getSentFlowers() {
        return sentFlowers;
    }

    public boolean isHasFlower() {
        return hasFlower;
    }

    public void setHasFlower(boolean hasFlower) {
        this.hasFlower = hasFlower;
    }

    public TrashCan getTrashCan() {
        return trashCan;
    }

    public void setTrashCan(TrashCan trashCan) {
        this.trashCan = trashCan;
    }

    public int getFriendshipWithUser(String username) {
        for (Player player : friendshipWithOtherUsers.keySet()) {
            if (player.username.equals(username)) {
                return friendshipWithOtherUsers.get(player);
            }
        }
        return 0;
    }

    public void setFriendshipWithUser(String username, int friendshipWithUser) {
        for (Player player : friendshipWithOtherUsers.keySet()) {
            if (player.username.equals(username)) {
                friendshipWithOtherUsers.put(player, friendshipWithUser);
            }
        }
    }


    public void update(float delta) {
        if (needToGoHome && isInFarm()) {
            needToGoHome = false;
            GameClient.send("dayEnded",1);
        }
        if (isRotatingToPassedOut || passedOutRotation > 0) {
            float targetRotation = isPassedOut ? 90f : 0f;

            // محاسبه پیشرفت انیمیشن (2 ثانیه طول می‌کشد)
            rotationProgress = Math.min(1f, rotationProgress + delta / 2f);

            // محاسبه چرخش با Interpolation برای حرکت نرم
            passedOutRotation = Interpolation.sine.apply(0f, targetRotation, rotationProgress);

            // اگر انیمیشن تمام شد
            if (rotationProgress >= 1f) {
                isRotatingToPassedOut = false;
            }
        }
        if (isPassedOut) return;
        float speed = 200 * delta;
        float dx = 0, dy = 0;
        if (isCurrent) {
            if (!GameView.pauseGame) {
                if (Gdx.input.isKeyPressed(Input.Keys.W)) dy += speed;
                if (Gdx.input.isKeyPressed(Input.Keys.S)) dy -= speed;
                if (Gdx.input.isKeyPressed(Input.Keys.A)) dx -= speed;
                if (Gdx.input.isKeyPressed(Input.Keys.D)) dx += speed;
                setFloatX(getFloatX() + dx);
                setFloatY(getFloatY() + dy);
                walkingTime += delta;
                if (dx != 0 || dy != 0) sprite.setRegion(getAnimationKeyFrame(getDirection(dx, dy)));
                if (!isWalking && (dx != 0 || dy != 0)) {
                    GameClient.send("startWalking", getDirection(dx, dy));
                } else if (isWalking && (dx == 0 && dy == 0)) {
                    walkingTime = 0;
                    GameClient.send("stopWalking", List.of(getFloatX(), getFloatY()));
                } else if (isWalking && lastDirection!=getDirection(dx, dy)) {
                    GameClient.send("startWalking", getDirection(dx, dy));
                }
                isWalking = (dx != 0 || dy != 0);
                if (isWalking) lastDirection = getDirection(dx, dy);
            }
        } else if (lastDirection > 0) {
            switch (lastDirection) {
                case 1:
                case 3:
                    dx = dx + (lastDirection-2) * speed;
                case 2:
                    dy += speed;
                    break;
                case 4:
                    dx -= speed;
                    break;
                case 6:
                    dx += speed;
                    break;
                case 7:
                case 9:
                    dx = dx + (lastDirection-8) * speed;
                case 8:
                    dy -= speed;
                    break;
            }
            setFloatX(getFloatX() + dx);
            setFloatY(getFloatY() + dy);
            walkingTime += delta;
            sprite.setRegion(getAnimationKeyFrame(lastDirection));
        }
        if (isEating) {
            eatTimer -= delta;
            if (eatTimer <= 0) {
                isEating = false;
                currentFood = null;
                currentItem = null; // حذف غذا از دست بازیکن
            }
        }
        if (isWatering){
            wateringTime += delta;
            if (wateringTime<1.4){
                if (currentItem.getSprite().isFlipX()) currentItem.getSprite().rotate(0.5f);
                else currentItem.getSprite().rotate(-0.5f);
            }
            if (wateringTime>1.4){
                if (currentItem.getSprite().isFlipX()) currentItem.getSprite().rotate(-0.5f);
                else currentItem.getSprite().rotate(0.5f);
                if (wateringTime>2.8) {
                    isWatering = false;
                    wateringTime = 0;
                    currentItem.getSprite().setRotation(0);
                }
            }
        }
    }

    public TextureRegion getAnimationKeyFrame(int direction) {
        if (animationWalkUp == null) {
            animationWalkUp = GameAssetManager.getInstance().getCharacterAnimation("walkUp");
            animationWalkDown = GameAssetManager.getInstance().getCharacterAnimation("walkDown");
            animationWalkRight = GameAssetManager.getInstance().getCharacterAnimation("walkRight");
            animationWalkLeft = GameAssetManager.getInstance().getCharacterAnimation("walkLeft");
        }
        switch (direction) {
            case 1:
            case 2:
            case 3:
                return animationWalkUp.getKeyFrame(walkingTime, true);
            case 4:
                return animationWalkLeft.getKeyFrame(walkingTime, true);
            case 6:
                return animationWalkRight.getKeyFrame(walkingTime, true);
            case 7:
            case 8:
            default:
                return animationWalkDown.getKeyFrame(walkingTime, true);
        }
    }

    public void startWalking(int direction) {
        lastDirection = direction;
        walkingTime = 0;
    }

    public void stopWalking(float x, float y) {
        lastDirection = 0;
        walkingTime = 0;
        setFloatX(x);
        setFloatY(y);
    }

    public void draw() {
        if (showNearbyFreeTiles){
            int[] dx = {-1,0,1};
            int[] dy = {0,-1,1};
            for (int i = 0; i < dx.length; i++) {
                for (int j = 0; j < dy.length; j++) {
                    Tile tile = game.getGameMap().getTile(x+dx[i],y+dy[j]);
                    if (tile!=null && tile.getGameObject().getName().equals("empty") && tile.getGround().equals(Ground.SOIL)) {
                        Sprite sprite = new Sprite(GameAssetManager.getInstance().getFreeTileTexture());
                        sprite.setSize(TILE_SIZE,TILE_SIZE);
                        sprite.setPosition((x+dx[i])*TILE_SIZE,(y+dy[j])*TILE_SIZE);
                        sprite.setAlpha(0.5f);
                        sprite.draw(batch);
                    }
                }
            }
        }
        if (currentItem!=null && lastDirection!=8 && !isEating) {
            Sprite currentSprite = currentItem.getSprite();
            currentSprite.setSize(50,50);
            switch (lastDirection){
                case 1:
                case 2:
                case 3:
                    currentSprite.setX(getFloatX());
                    currentSprite.setY(getFloatY()+24);
                    currentSprite.setFlip(false, false);
                    break;
                case 4:
                    currentSprite.setX(getFloatX()-24);
                    currentSprite.setY(getFloatY()+24);
                    currentSprite.setFlip(true, false);
                    break;
                case 6:
                    currentSprite.setX(getFloatX()+32);
                    currentSprite.setY(getFloatY()+24);
                    currentSprite.setFlip(false, false);
                    break;
            }
            currentSprite.draw(batch);
        }
        getSprite().draw(batch);
        if (lastDirection>6 && currentItem!=null && !isEating) {
            Sprite currentSprite = currentItem.getSprite();
            currentSprite.setX(getFloatX());
            currentSprite.setY(getFloatY()+24);
            currentSprite.setFlip(true, false);
            currentSprite.draw(batch);
        }

        if (isEating && currentFood != null) {
            drawEatingAnimation();
        }
        sprite.setRotation(passedOutRotation);

    }

    public boolean isInFarm() {
        return x>farm.getX() && x<farm.getX()+farm.getWidth() && y>farm.getY() && y<farm.getY()+farm.getHeight();
    }

    private void drawEatingAnimation() {
        Sprite foodSprite = currentFood.getSprite();

        // محاسبه مقدار fade (از ۱ به ۰ می‌رود)
        float alpha = eatTimer / EAT_DURATION;

        // محاسبه اندازه (کمی کوچک می‌شود)
        float scale = 0.7f + 0.3f * alpha;

        // محاسبه موقعیت (کمی بالا می‌رود)
        float yOffset = TILE_SIZE * (1 - alpha);

        // تنظیم خصوصیات Sprite
        foodSprite.setPosition(
            getFloatX() + TILE_SIZE/2 - foodSprite.getWidth()/2 * scale,
            getFloatY() + yOffset
        );
        foodSprite.setSize(
            foodSprite.getWidth() * scale,
            foodSprite.getHeight() * scale
        );
        foodSprite.setAlpha(alpha);

        // رسم Sprite
        foodSprite.draw(batch);

        // بازگرداندن مقادیر به حالت اولیه
        foodSprite.setAlpha(1f);
    }

    public void setIsWatering(boolean b) {
        isWatering = b;
    }
}
