package models;

import models.buildings.*;
import models.livingThing.Animal;
import models.livingThing.NPC;
import models.tools.TrashCan;
import models.tools.Inventory;

import java.util.*;

public class User {
    private String username;
    private String password;
    private String nickName;
    private String email;
    private boolean isMale;
    private int id;
    private GameObject currentItem;
    private int energy = 200;
    private boolean unlimitedEnergy = false;
    private HashMap<Integer,String> questions;
    private boolean isLoggedIn;
    private int maxMoney;
    private int gamesPlayed;
    private int currentGameId = 0;
    private Building currentBuilding;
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
    private ArrayList<Recipe> craftingRecipes;
    private ArrayList<Recipe> cookingRecipes;
    private HashMap<Animal,Integer> animalFriendships = new HashMap<>();
    private int money;
    private boolean hasMessage;
    private boolean hasGift;
    private boolean hasTrade;
    private boolean hasMarriageRequest;
    private boolean hasFlower;
    private HashMap<User,Integer> friendshipWithOtherUsers = new HashMap<>();
    private HashMap<User,String> talkHistory= new HashMap<>();
    private HashMap<User, ArrayList<Gift>> receivedGifts= new HashMap<>();
    private HashMap<User, ArrayList<Gift>> gaveGifts= new HashMap<>();
    private boolean isAskedForMarriage;
    private HashMap<User,ArrayList<Trade>> tradesHistory= new HashMap<>();
    private HashMap<User,ArrayList<Trade>> activeTrades= new HashMap<>();
    private User spouse;
    private Map<User, String> pendingMarriageRequests = new HashMap<>();
    private long halfEnergyUntil = 0;
    private Set<User> sentFlowers = new HashSet<>();

    private HashMap<NPC,Integer> npcFriendships = new HashMap<>();
    private HashMap<NPC,Integer> npcFriendshipCoefficient = new HashMap<>();
    private HashMap<NPC,Boolean> npcGiveGift = new HashMap<>();
    private ArrayList<String> activeQuests = new ArrayList<>();

    private ArrayList<Recipe> gainedCraftingRecipes;
    private ArrayList<Recipe> gainedCookingRecipes;

    public ArrayList<Recipe> getGainedCraftingRecipes() {
        return gainedCraftingRecipes;
    }

    public ArrayList<Recipe> getGainedCookingRecipes() {
        return gainedCookingRecipes;
    }

    private boolean isPassedOut;

    public void setIsPassedOut(boolean passedOut) {
        isPassedOut = passedOut;
    }

    public boolean getIsPassedOut() {
        return isPassedOut;
    }

    private void checkIfFeinted() {}
    private boolean upgradedToolToday = false;

    public User(String username, String password, String nickName, String email, boolean isMale, HashMap<Integer, String> questions) {
        this.username = username;
        this.password = password;
        this.nickName = nickName;
        this.email = email;
        this.isMale = isMale;
        this.questions = questions;
        for (NPC npc: NPC.values()){
            npcFriendships.put(npc,0);
            npcFriendshipCoefficient.put(npc,1);
            activeQuests.add(npc.getName().toLowerCase()+" first quest");
            npcGiveGift.put(npc,false);
        }
        this.gainedCookingRecipes = new ArrayList<>();
        this.gainedCraftingRecipes = new ArrayList<>();
        gainedCraftingRecipes.add(Recipe.MAYONNAISE_MACHINE);
        gainedCraftingRecipes.add(Recipe.SCARECROW);
        gainedCraftingRecipes.add(Recipe.FURNACE);
        gainedCookingRecipes.add(Recipe.FRIED_EGG);
        gainedCookingRecipes.add(Recipe.BAKED_FISH);
        gainedCookingRecipes.add(Recipe.SALAD);
    }
    public void addAnimal(Animal animal) {
        animalFriendships.put(animal,0);
    }
    public void increaseAnimalFriendship(Animal animal, int amount) {
        animalFriendships.put(animal,Math.min(animalFriendships.get(animal)+amount,1000));
    }
    public void showTrade(){};
    public HashMap<Integer, String> getQuestions() {return questions;}
    public void increaseNPCFriendship(NPC npc,int amount){
        int level = npcFriendships.get(npc)/200;
        npcFriendships.put(npc,Math.min(799,npcFriendships.get(npc)+amount));
        int level2 = npcFriendships.get(npc)/200;
        if (level!=level2){
            switch (level2){
                case 1: activeQuests.add(npc.getName().toLowerCase()+" second quest");
                case 2: npcFriendshipCoefficient.put(npc,2);
                case 3: npcGiveGift.put(npc,true);
            }
        }
    }
    public int getNpcCoefficient(NPC npc){
        return npcFriendshipCoefficient.get(npc);
    }
    public Tile getTile(int direction){
        /* 1 2 3
           4 5 6
           7 8 9
         */
        if (direction == 5 || direction < 1 || direction > 9) throw new IndexOutOfBoundsException();
        int[] dx = { -1,  0,  1, -1, 0, 1, -1, 0, 1 };
        int[] dy = { -1, -1, -1,  0, 0, 0,  1, 1, 1 };
        GameMap gameMap = App.getCurrentGame().getGameMap();
        return gameMap.getTile(x+dx[direction], y+dy[direction]);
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

    public String getPassword() {return password;}

    public void setPassword(String password) {this.password = password;}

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

    public void increaseEnergy(int amount) {
        if(unlimitedEnergy) { return;}
        this.energy += amount;
        if(this.energy > 200){
            this.energy = 200;
        }
    }

    public void setUnlimitedEnergy() {
        this.unlimitedEnergy = true;
    }

    public boolean hasEnoughEnergy(int energyNeeded) {
        if(unlimitedEnergy || energy >= energyNeeded) { return true;}
        return false;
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
// yooo fuckkkkkkk
    public Building getCurrentBuilding() {
        return PierreGeneralStore.getInstance();
    }

    public void setCurrentBuilding(Building currentBuilding) {this.currentBuilding = currentBuilding;}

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
        //TODO
        return "aaaa";
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof User && ((User) o).username.equals(this.username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }
    public boolean isNearby(User other) {
        //TODO two users are near?
        return false;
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

    public void setSpouse(User spouse) { this.spouse = spouse; }
    public User getSpouse() { return spouse; }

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
}
