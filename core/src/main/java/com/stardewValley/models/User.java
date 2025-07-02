package models;

import models.buildings.Building;
import models.buildings.Farm;
import models.livingThing.Animal;
import models.livingThing.NPC;
import models.tools.Inventory;
import models.tools.TrashCan;

import java.util.*;

public class User {
    private final Map.Entry<Integer, String> questions;
    private final HashMap<Animal, Integer> animalFriendships = new HashMap<>();
    private final HashMap<User, Integer> friendshipWithOtherUsers = new HashMap<>();
    private final HashMap<User, String> talkHistory = new HashMap<>();
    private final HashMap<User, ArrayList<Gift>> receivedGifts = new HashMap<>();
    private final HashMap<User, ArrayList<Gift>> gaveGifts = new HashMap<>();
    private final HashMap<User, ArrayList<Trade>> tradesHistory = new HashMap<>();
    private final HashMap<User, ArrayList<Trade>> activeTrades = new HashMap<>();
    private final HashMap<GameObject, Integer> refrigerator = new HashMap<>();
    private final Map<User, String> pendingMarriageRequests = new HashMap<>();
    private final Set<User> sentFlowers = new HashSet<>();
    private final HashMap<NPC, Integer> npcFriendships = new HashMap<>();
    private final HashMap<NPC, Integer> npcFriendshipCoefficient = new HashMap<>();
    private final HashMap<NPC, Boolean> npcGiveGift = new HashMap<>();
    private final ArrayList<String> activeQuests = new ArrayList<>();
    private final Set<Recipe> gainedCraftingRecipes;
    private final Set<Recipe> gainedCookingRecipes;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private String nickName;
    private String email;
    private boolean isMale;
    private int id;
    private GameObject currentItem;
    private int energy = 200;
    private int turnEnergy = 0;
    private boolean unlimitedEnergy = false;
    private boolean isLoggedIn;
    private int maxMoney;
    private int gamesPlayed;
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
    private int money;
    private boolean hasMessage;
    private boolean hasGift;
    private boolean hasTrade;
    private boolean hasMarriageRequest;
    private boolean hasFlower;
    private boolean isAskedForMarriage;
    private User spouse;
    private long halfEnergyUntil = 0;
    private boolean isPassedOut;
    private boolean upgradedToolToday = false;

    public User(String username, String password, String nickName, String email, boolean isMale,
                Map.Entry<Integer, String> questions) {
        this.username = username;
        this.passwordSalt = PasswordUtil.generateSalt();
        this.passwordHash = PasswordUtil.hashPassword(password, passwordSalt);
        this.nickName = nickName;
        this.email = email;
        this.isMale = isMale;
        this.questions = questions;
        for (NPC npc : NPC.values()) {
            npcFriendships.put(npc, 0);
            npcFriendshipCoefficient.put(npc, 1);
            activeQuests.add(npc.getName().toLowerCase() + " first quest");
            npcGiveGift.put(npc, false);
        }
        inventory.addToInventory("hoe", 1);
        inventory.addToInventory("pickaxe", 1);
        inventory.addToInventory("axe", 1);
        inventory.addToInventory("watering can", 1);
        inventory.addToInventory("scythe", 1);
        this.gainedCookingRecipes = new HashSet<>();
        this.gainedCraftingRecipes = new HashSet<>();
        gainedCraftingRecipes.add(Recipe.MAYONNAISE_MACHINE);
        gainedCraftingRecipes.add(Recipe.SCARECROW);
        gainedCraftingRecipes.add(Recipe.FURNACE);
        gainedCookingRecipes.add(Recipe.FRIED_EGG);
        gainedCookingRecipes.add(Recipe.BAKED_FISH);
        gainedCookingRecipes.add(Recipe.SALAD);
    }

    public int getTurnEnergy() {return turnEnergy;}

    public void setTurnEnergy(int turnEnergy) {this.turnEnergy = turnEnergy;}

    public Set<Recipe> getGainedCraftingRecipes() {
        return gainedCraftingRecipes;
    }

    public Set<Recipe> getGainedCookingRecipes() {
        return gainedCookingRecipes;
    }

    public HashMap<NPC, Boolean> getNpcGiveGift() {return npcGiveGift;}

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
        isPassedOut = passedOut;
    }

    public void addAnimal(Animal animal) {
        animalFriendships.put(animal, 0);
    }

    public void increaseAnimalFriendship(Animal animal, int amount) {
        animalFriendships.put(animal, Math.min(animalFriendships.get(animal) + amount, 1000));
    }

    public void showTrade() {}

    public Map.Entry<Integer, String> getQuestions() {return questions;}

    public void increaseNPCFriendship(NPC npc, int amount) {
        int level = npcFriendships.get(npc) / 200;
        npcFriendships.put(npc, Math.min(799, npcFriendships.get(npc) + amount));
        int level2 = npcFriendships.get(npc) / 200;
        if (level != level2) {
            switch (level2) {
                case 3:
                    npcGiveGift.put(npc, true);
                case 2:
                    npcFriendshipCoefficient.put(npc, 2);
                    break;
                case 1:
                    activeQuests.add(npc.getName().toLowerCase() + " second quest");
            }
        }
    }

    public int getNpcCoefficient(NPC npc) {
        return npcFriendshipCoefficient.get(npc);
    }

    public Tile getTile(int direction) {
        /* 1 2 3
           4 5 6
           7 8 9
         */
        if (direction == 5 || direction < 1 || direction > 9) throw new IndexOutOfBoundsException();
        int[] dx = {-1, 0, 1, -1, 0, 1, -1, 0, 1};
        int[] dy = {-1, -1, -1, 0, 0, 0, 1, 1, 1};
        GameMap gameMap = App.getCurrentGame().getGameMap();
        return gameMap.getTile(x + dx[direction - 1], y + dy[direction - 1]);
    }

    public GameObject getCurrentItem() {
        return currentItem;
    }

    public void setCurrentItem(GameObject currentItem) {
        this.currentItem = currentItem;
    }

    public HashMap<Animal, Integer> getAnimalFriendships() {return animalFriendships;}

    public HashMap<User, Integer> getFriendshipWithOtherUsers() {return friendshipWithOtherUsers;}

    public HashMap<User, String> getTalkHistory() {return talkHistory;}

    public HashMap<User, ArrayList<Gift>> getReceivedGifts() {return receivedGifts;}

    public HashMap<User, ArrayList<Gift>> getGaveGifts() {return gaveGifts;}

    public HashMap<User, ArrayList<Trade>> getTradesHistory() {return tradesHistory;}

    public int getCurrentGameId() {
        return currentGameId;
    }

    public void setCurrentGameId(int currentGameId) {
        this.currentGameId = currentGameId;
    }

    public HashMap<User, ArrayList<Trade>> getActiveTrades() {return activeTrades;}

    public HashMap<NPC, Integer> getNpcFriendships() {return npcFriendships;}

    public ArrayList<String> getActiveQuests() {return activeQuests;}

    public String getUsername() {return username;}

    public void setUsername(String username) {this.username = username;}

    public void setPassword(String password) {
        this.passwordSalt = PasswordUtil.generateSalt();
        this.passwordHash = PasswordUtil.hashPassword(password, passwordSalt);
    }

    public String getNickName() {return nickName;}

    public void setNickName(String nickName) {this.nickName = nickName;}

    public String getEmail() {return email;}

    public void setEmail(String email) {this.email = email;}

    public boolean isMale() {return isMale;}

    public void setMale(boolean male) {isMale = male;}

    public int getId() {return id;}

    public void setId(int id) {this.id = id;}

    public int getEnergy() {return energy;}

    public void setEnergy(int energy) {
        this.energy = energy;
    }

    public void cheatSetEnergy(int energy) {
        this.energy = energy;
        turnEnergy = 0;
    }

    public boolean increaseEnergy(int amount) {
        if (unlimitedEnergy) {return true;}
        if (turnEnergy - amount > 50) return false;
        this.energy += amount;
        turnEnergy -= amount;
        if (this.energy > 200) {
            this.energy = 200;
        }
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

    public boolean isLoggedIn() {return isLoggedIn;}

    public void setLoggedIn(boolean loggedIn) {isLoggedIn = loggedIn;}

    public int getMaxMoney() {return maxMoney;}

    public void setMaxMoney(int maxMoney) {this.maxMoney = maxMoney;}

    public int getGamesPlayed() {return gamesPlayed;}

    public void setGamesPlayed(int gamesPlayed) {this.gamesPlayed = gamesPlayed;}

    public Building getCurrentBuilding() {
        if (App.getCurrentGame().getGameMap().getTile(x, y).getArea() instanceof Building) {
            return (Building) App.getCurrentGame().getGameMap().getTile(x, y).getArea();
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

    public void setMoney(int money) {this.money = money;}

    public boolean isAskedForMarriage() {return isAskedForMarriage;}

    public void setAskedForMarriage(boolean askedForMarriage) {isAskedForMarriage = askedForMarriage;}

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}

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

    @Override
    public int hashCode() {
        return username.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof User && ((User) o).username.equals(this.username);
    }

    public boolean isNearby(User other) {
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

    public User getSpouse() {return spouse;}

    public void setSpouse(User spouse) {this.spouse = spouse;}

    public void setPendingMarriageRequest(User sender, String ringName) {
        pendingMarriageRequests.put(sender, ringName);
    }

    public String getPendingMarriageRequest(User sender) {
        return pendingMarriageRequests.get(sender);
    }

    public void clearMarriageRequest(User sender) {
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

    public Set<User> getSentFlowers() {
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
        for (User user : friendshipWithOtherUsers.keySet()) {
            if (user.username.equals(username)) {
                return friendshipWithOtherUsers.get(user);
            }
        }
        return 0;
    }

    public void setFriendshipWithUser(String username, int friendshipWithUser) {
        for (User user : friendshipWithOtherUsers.keySet()) {
            if (user.username.equals(username)) {
                friendshipWithOtherUsers.put(user, friendshipWithUser);
            }
        }
    }

    public boolean checkPassword(String oldPassword) {
        return PasswordUtil.hashPassword(oldPassword, passwordSalt).equals(passwordHash);
    }
}
