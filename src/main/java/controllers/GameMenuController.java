package controllers;

import models.*;
import models.buildings.*;
import models.tools.Inventory;
import models.tools.Tool;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class GameMenuController {
    private static Game game;
    public static void handleTurns(Scanner scanner) {
        System.out.println("Turn of " + game.getCurrentPlayer().getNickName());
        if (game.isGameDeletion()){
            if (game.getCurrentPlayer().isAgreedToDelete()){
                App.setIsGameStarted(false);
                App.setGame(null);
                game = null;
                System.out.println("Game deleted! You are now in game menu.");
            }
            while (true) {
                System.out.println("Do you want to delete this game? (y/n)");
                String answer = scanner.nextLine();
                if (answer.equals("y")) {
                    game.getCurrentPlayer().setAgreedToDelete(true);
                    System.out.println("You agreed to delete this game.turn skipped.");
                    return;
                } else if (answer.equals("n")) {
                    game.getCurrentPlayer().setAgreedToDelete(false);
                    game.setGameDeletion(false);
                    System.out.println(game.getCurrentPlayer().getNickName() + " disagreed to delete this game.");
                    return;
                }
            }

        }
    }
    public static Result newGame(String users, Scanner scanner){
        String[] players = users.split("\\s+");
        if(players.length == 0) return new Result(false,"The user flag is empty");
        if(players.length > 3) return new Result(false,"Too many players");
        if(App.getCurrentUser().getCurrentGameId()!=0) return new Result(false,"You are already in a game");
        ArrayList<User> playerList = new ArrayList<>();
        for (String player : players) {
            User user = App.getUser(player);
            if (user == null) return new Result(false, "User " + player + " not found");
            if (user.getCurrentGameId() != 0) return new Result(false, player + " is already in a game");
            playerList.add(user);
        }
        App.setGame(new Game(playerList));
        game = App.getGame();
        game.setOwner(App.getCurrentUser());
        selectFarm(scanner);
        generateMap();
        return new Result(true,"Game started!");
    }
    public static void selectFarm(Scanner scanner){
        ArrayList<User> playerList = game.getPlayers();
        for (int i =0 ;i < playerList.size();i++){
            System.out.println(playerList.get(i).getNickName() + ", please select a map with \"game map <number of map from 1 to 4>\"");
            while (true) {
                String input = scanner.nextLine();
                if (input.matches("game map \\d*")){
                    int farmNumber = Integer.parseInt(input.split(" ")[2]);
                    if (farmNumber<1 || farmNumber > 4) {
                        System.out.println("Invalid farm number!");
                        continue;
                    }
                    playerList.get(i).setFarm(switch (farmNumber){
                        case 1-> Farm.getInstance1();
                        case 2-> Farm.getInstance2();
                        case 3-> Farm.getInstance3();
                        case 4-> Farm.getInstance4();
                        default -> null;
                    });
                    playerList.get(i).getFarm().setPosition((i%2)*70,(i/2)*75);
                    game.getGameMap().addFarm(playerList.get(i).getFarm());
                    break;
                }
                System.out.println("Please select a map with \"game map <number of map from 1 to 4>\"");
            }
        }

    }
    public static void generateMap(){
        var map = game.getGameMap();
        map.addBuilding(FishShop.getInstance());
        map.addBuilding(JojoMart.getInstance());
        map.addBuilding(PierreGeneralStore.getInstance());
        map.addBuilding(StarDropSaloon.getInstance());
        map.addBuilding(MarnieRanch.getInstance());
        map.addBuilding(CarpenterShop.getInstance());
        map.addBuilding(Blacksmith.getInstance());
        map.addBuilding(new NPCHome(35,0,8,8));
        map.addBuilding(new NPCHome(0,35,10,23));
        map.addBuilding(new NPCHome(43,44,11,10));
        map.addBuilding(new NPCHome(89,41,11,11));
        map.addBuilding(new NPCHome(43,90,14,10));
        map.addArea(new Lake(46,0,7,23));
        map.addArea(new Quarry(30,96,13,4));
        map.addArea(new Quarry(57,96,13,4));

        map.getAreas().forEach(area -> fillArea(map,area));
        map.getBuildings().forEach(building -> fillArea(map,building));
        for (Farm farm : map.getFarms()){
            fillArea(map,farm.getHome());
            fillArea(map,farm.getGreenhouse());
            farm.getLakes().forEach(lake -> fillArea(map,lake));
            farm.getQuarries().forEach(quarry -> fillArea(map,quarry));
        }

        //TODO generateRandomObjects();
    }
    public static void fillArea(GameMap map, Area area){
        for (int i = 0;i<area.getWidth();i++){
            for (int j = 0;j<area.getHeight();j++){
                map.setBuilding(i,j,area);
            }
        }
    }
    public static Result loadGame() {
        if (App.getCurrentUser().getCurrentGameId()==0) return new Result(false,"You are not in a game!");
        //TODO load
        return new Result(true,"Game started!");
    }
    public static Result exitGame() {
        if (!App.getCurrentUser().equals(game.getOwner())) return new Result(false,"Only the starter of the game can exit the game!");
        //TODO save
        App.setIsGameStarted(false);
        App.setGame(null);
        game = null;
        return new Result(true,"Game exited!");
    }
    public static Result deleteGame(){
        game.setGameDeletion(true);
        game.increaseTurn();
        return new Result(true,"Your request to delete the game will be sent to other players! your turn skipped");
    }
    public static Result nextTurn(){
        game.increaseTurn();
        if (game.getTurn()==0) game.getDateAndTime().nextHour();
        return new Result(true,"Your turn skipped!");
    }


    public static Result showTime(){
        return new Result(true,"It's " + game.getDateAndTime().getTime() + ":00.");
    }

    public static Result showDate(){
        return new Result(true,"It's " + game.getDateAndTime().getTime() + ":00" +
                " on " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDateTime(){
        return new Result(true,"It's " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDayOfTheWeek(){
        return new Result(true,"It's " + game.getDateAndTime().getDayOfWeek());
    }

    public static Result cheatAdvanceTime(int hours){
        for (int i = 0; i < hours; i++) {
            game.getDateAndTime().nextDay();
            //TODO, Giah
        }
        return new Result(true,hours + "hours passed!");
    }

    public static Result cheatAdvanceDate(int  days){
        for (int i = 0; i < days; i++) {
        game.getDateAndTime().nextHour();
        //TODO, Giah
        }
        return new Result(true,days + "hours passed!");
    }

    public static Result showSeason(){return null;}
    public static Result cheatThor(int x,int y){return null;}
    public static Result showWeather(){return null;}
    public static Result forecastWeather(){return null;}
    public static Result cheatSetWeather(){return null;}
    public static Result buildGreenhouse(){return null;}
    public static Result walk(int x,int y){return null;}
    public static Result printMap(int x,int y,int size){return null;}
    public static Result helpReadingMap(){return null;}

    public static Result showEnergy() {
        return new Result(true,"You have " + game.getCurrentPlayer().getEnergy() + " energy");
    }

    public static Result cheatSetEnergy(int value) {
        game.getCurrentPlayer().setEnergy(value);
        return new Result(true,"You have " + game.getCurrentPlayer().getEnergy() + " energy now!");
    }

    public static Result cheatUnlimitedEnergy() {
        game.getCurrentPlayer().setUnlimitedEnergy();
        game.getCurrentPlayer().setEnergy(200);
        return new Result(true,"You have unlimited energy now!");
    }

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
    public static Result useTool(int direction) {return null;}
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
