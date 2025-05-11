package models;

import models.buildings.Building;
import models.buildings.Farm;
import models.livingThing.Animal;
import models.livingThing.NPC;
import models.tools.Inventory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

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

    private int farmExperience;
    private int mineExperience;
    private int natureExperience;
    private int fishingExperience;
    private HashMap<Animal,Integer> animalFriendships;
    private int money;
    private HashMap<User,Integer> friendshipWithOtherUsers;
    private HashMap<User,String> talkHistory;
    private HashMap<User,Gift> receivedGifts;
    private HashMap<User,Gift> gaveGifts;
    private boolean isAskedForMarriage;
    private HashMap<User,ArrayList<Trade>> tradesHistory;
    private HashMap<User,ArrayList<Trade>> activeTrades;
    private HashMap<NPC,Integer> npcFriendships;
    private ArrayList<String> activeQuests;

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
    public User(String username, String password, String nickName, String email,
                boolean isMale, HashMap<Integer, String> questions) {
        this.username = username;
        this.password = password;
        this.nickName = nickName;
        this.email = email;
        this.isMale = isMale;
        this.questions = questions;
        this.gainedCookingRecipes = new ArrayList<>();
        this.gainedCraftingRecipes = new ArrayList<>();
        gainedCraftingRecipes.add(Recipe.MAYONNAISE_MACHINE);
        gainedCraftingRecipes.add(Recipe.SCARECROW);
        gainedCraftingRecipes.add(Recipe.FURNACE);
    }
    public void showTrade(){};
    public HashMap<Integer, String> getQuestions() {return questions;}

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

    public HashMap<User, Gift> getReceivedGifts() {return receivedGifts;}

    public HashMap<User, Gift> getGaveGifts() {return gaveGifts;}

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

    public Building getCurrentBuilding() {return currentBuilding;}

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


}
