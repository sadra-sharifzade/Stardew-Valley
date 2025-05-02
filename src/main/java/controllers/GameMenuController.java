package controllers;

import models.*;
import models.tools.Hoe;
import models.tools.Inventory;
import models.tools.Tool;

import java.util.Scanner;

public class GameMenuController {
    private static Game game;
    public static Result showTurns(){
        return new Result(true,"Turn of " + game.getCurrentPlayer().getNickName());
    }

    //TODO  Add user game played
    public static Result newGame(String users, Scanner scanner){
        String[] players = users.split("\\s+");
        if(players.length == 0) return new Result(false,"The user flag is empty");
        if(players.length > 3) return new Result(false,"Too many players");
        if(App.getCurrentUser().getCurrentGameId()!=0) return new Result(false,"You are already in a game");
        for (String player : players) {
            User user = App.getUser(player);
            if (user == null) return new Result(false, "User " + player + " not found");
            if (user.getCurrentGameId() != 0) return new Result(false, player + " is already in a game");
        }
        App.setGame(new Game());
        game = App.getGame();
        selectFarm(scanner);
        return new Result(true,"Game started!");
    }
    public static void selectFarm(Scanner scanner){
        
    }
    public static Result loadGame() {return null;}

    //TODO update max money earned by user
    public static Result exitGame() {return null;}
    public static Result deleteGame(){return null;}
    public static Result nextTurn(){return null;}
    public static Result showTime(){return null;}
    public static Result showDate(){return null;}
    public static Result showDateTime(){return null;}
    public static Result showDayOfTheWeek(){return null;}
    public static Result cheatAdvanceTime(int hour){return null;}
    public static Result cheatAdvanceDate(int  days){return null;}
    public static Result showSeason(){return null;}
    public static Result cheatThor(int x,int y){return null;}
    public static Result showWeather(){return null;}
    public static Result forecastWeather(){return null;}
    public static Result cheatSetWeather(){return null;}
    public static Result buildGreenhouse(){return null;}
    public static Result walk(int x,int y){return null;}
    public static Result printMap(int x,int y,int size){return null;}
    public static Result helpReadingMap(){return null;}
    public static Result showEnergy() {return null;}
    public static Result cheatSetEnergy(int value) {return null;}
    public static Result cheatUnlimitedEnergy() {return null;}
    public static Result showInventory() {return null;}
    public static Result deleteFromInventory(String itemName,int number) {return null;}


    public static Result equipTool(String toolName) {
        User user = App.getCurrentUser();
        Inventory inventory = user.getInventory();

        Tool selectedTool = (Tool) inventory.getGameObject(toolName);

        if (selectedTool == null) {
            return new Result(false,"Tool not found in inventory!");
        }

        user.setCurrentItem(selectedTool);

        return new Result(false ,"Equipped " + toolName);
    }


    public static Result showCurrentTool() {
        User user = App.getCurrentUser();
        GameObject current = user.getCurrentItem();

        if (current == null) {
            return new Result(false, "No item is currently equipped.");
        }

        if (!(current instanceof Tool)) {
            return new Result(false, "Current item is not a tool.");
        }

        Tool tool = (Tool) current;
        return new Result(true, "Current equipped tool: " + tool.getName());
    }


    public static Result showAvailableTools() {
        User user = App.getCurrentUser();
        Inventory inventory = user.getInventory();

        StringBuilder toolList = new StringBuilder("Tools in inventory:\n");

        boolean hasTools = false;
        for (GameObject obj : inventory.getDaraiy().keySet()) {
            if (obj instanceof Tool) {
                toolList.append("- ").append(obj.getName()).append("\n");
                hasTools = true;
            }
        }

        if (!hasTools) {
            return new Result(false, "No tools found in inventory.");
        }

        return new Result(true, toolList.toString().trim());
    }

    //TODO needs GameObject and forging
    public static Result upgradeTool(String toolName) {return null;}
    public static Result useTool(int direction) {
        return null;
    }
    public static Result showCraftInfo(String craftName) {return null;}
    public static Result plant(String seedName,int direction) {return null;}
    public static Result showPlantInfo(int x, int y) {return null;}
    public static Result fertilizePlant(String fertilizerName,int direction) {return null;}
    public static Result howMuchWaterInBucket(){return null;}
    public static Result showCraftingRecipes() {return null;}
    public static Result craftItem(String itemName) {return null;}
    public static Result placeItemOnTheGround(String itemName, int direction) {return null;}
    public static Result cheatAddItem(String itemName, int count) {return null;}
    public static Result putToRefrigerator(String itemName) {return null;}
    public static Result pickFromRefrigerator(String itemName) {return null;}
    public static Result showCookingRecipes() {return null;}
    public static Result prepareFoodRecipe(String recipeName) {return null;}
    public static Result eat(String foodName) {return null;}
    public static Result buildBuilding(String buildingName,int x, int y) {return null;}
    public static Result buyAnimal(String animalName,String givenName){return null;}
    public static Result petAnimal(String name) {return null;}
    public static Result cheatSetFriendshipAmount(String name,int amount) {return null;}
    public static Result showAllAnimals() {return null;}
    public static Result shepherdAnimals(String animalName,int x,int y) {return null;}
    public static Result feedAnimal(String animalName) {return null;}
    public static Result showRemainingAnimalProducts(){return null;}
    public static Result collectAnimalProducts(String animalName) {return null;}
    public static Result sellAnimal(String animalName) {return null;}
    public static Result startFishing(String fishingPole) {return null;}
    public static Result useArtisan(String artisanName, String itemName) {return null;}
    public static Result showAllProducts() {return null;}
    public static Result showAllAvailableProducts() {return null;}
    public static Result purchaseProduct(String productName, int count) {return null;}
    public static Result cheatAddMoney(int money) {return null;}
    public static Result sellProduct(String productName,int count) {return null;}
    public static Result showAllFriendships() {return null;}
    public static Result talk(String username,String message) {return null;}
    public static Result showTalkHistory(String username) {return null;}
    public static Result sendGift(String username,String itemName,int amount) {return null;}
    public static Result showGiftList() {return null;}
    public static Result rateGift(int giftNumber,double rate) {return null;}
    public static Result showGiftHistory(String username) {return null;}
    public static Result hug(String username) {return null;}
    public static Result buyFlower(String username) {return null;}
    public static Result askForMarriage(String username, String ringName) {return null;}
    public static Result respondToMarriageRequest(String username, String acceptance) {return null;}
    public static Result startTrade() {return null;}
    public static Result trade(String username,String type,String itemName,int amount,int price) {return null;}
    public static Result trade(String username,String type,String itemName,int amount,String targetItemName,int targetItemAmount) {return null;}
    public static Result showTradeList() {return null;}
    public static Result respondToTradeRequest(int id, String acceptance) {return null;}
    public static Result showTradeHistory() {return null;}
    public static Result meetNPC(String npcName) {return null;}
    public static Result giveGiftToNPC(String npcName,String itemName) {return null;}
    public static Result listNPCFriendshipLevels() {return null;}
    public static Result showQuests() {return null;}
    public static Result finishQuest(int questIndex) {return null;}

}
