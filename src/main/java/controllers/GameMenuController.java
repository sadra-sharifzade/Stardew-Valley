package controllers;

import models.*;
import models.buildings.*;
import models.enums.Season;
import models.tools.Inventory;
import models.tools.Tool;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class GameMenuController {
    private static Game game;

    public static void handleTurns(Scanner scanner) {
        System.out.println("Turn of " + game.getCurrentPlayer().getNickName());
        if (game.isGameDeletion()) {
            if (game.getCurrentPlayer().isAgreedToDelete()) {
                App.setIsGameStarted(false);
                App.setCurrentGame(null);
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

    public static Result newGame(String users, Scanner scanner) {
        String[] players = users.split("\\s+");
        if (players.length == 0) return new Result(false, "The user flag is empty");
        if (players.length > 3) return new Result(false, "Too many players");
        if (App.getCurrentUser().getCurrentGameId() != 0) return new Result(false, "You are already in a game");
        ArrayList<User> playerList = new ArrayList<>();
        for (String player : players) {
            User user = App.getUser(player);
            if (user == null) return new Result(false, "User " + player + " not found");
            if (user.getCurrentGameId() != 0) return new Result(false, player + " is already in a game");
            playerList.add(user);
        }
        playerList.add(App.getCurrentUser());
        App.setCurrentGame(new Game(playerList));
        game = App.getCurrentGame();
        game.setOwner(App.getCurrentUser());
        selectFarm(scanner);
        generateMap();
        App.setIsGameStarted(true);
        return new Result(true, "Game started!");
    }

    public static void selectFarm(Scanner scanner) {
        ArrayList<User> playerList = game.getPlayers();
        for (int i = 0; i < playerList.size(); i++) {
            System.out.println(playerList.get(i).getNickName() + ", please select a map with \"game map <number of map from 1 to 4>\"");
            while (true) {
                String input = scanner.nextLine();
                if (input.matches("game map \\d*")) {
                    int farmNumber = Integer.parseInt(input.split(" ")[2]);
                    if (farmNumber < 1 || farmNumber > 4) {
                        System.out.println("Invalid farm number!");
                        continue;
                    }
                    playerList.get(i).setFarm(switch (farmNumber) {
                        case 1 -> Farm.getInstance1();
                        case 2 -> Farm.getInstance2();
                        case 3 -> Farm.getInstance3();
                        case 4 -> Farm.getInstance4();
                        default -> null;
                    });
                    playerList.get(i).getFarm().setPosition((i % 2) * 70, (i / 2) * 75);
                    game.getGameMap().addFarm(playerList.get(i).getFarm());
                    int xx = (i % 2) * 70;
                    int yy = (i / 2) * 75;
                    for (int f = 0; f < 30; f++) {
                        game.getGameMap().setGameObject(xx + f, yy, "fence");
                        game.getGameMap().setGameObject(xx + f, yy + 24, "fence");
                    }
                    for (int f = 0; f < 25; f++) {
                        game.getGameMap().setGameObject(xx, yy + f, "fence");
                        game.getGameMap().setGameObject(xx + 29, yy + f, "fence");
                    }
                    break;
                }
                System.out.println("Please select a map with \"game map <number of map from 1 to 4>\"");
            }
        }
    }

    public static void generateMap() {
        var map = game.getGameMap();
        map.addBuilding(FishShop.getInstance());
        map.addBuilding(JojoMart.getInstance());
        map.addBuilding(PierreGeneralStore.getInstance());
        map.addBuilding(StarDropSaloon.getInstance());
        map.addBuilding(MarnieRanch.getInstance());
        map.addBuilding(CarpenterShop.getInstance());
        map.addBuilding(Blacksmith.getInstance());
        map.addBuilding(new NPCHome(35, 0, 8, 8));
        map.addBuilding(new NPCHome(0, 35, 10, 23));
        map.addBuilding(new NPCHome(43, 44, 11, 10));
        map.addBuilding(new NPCHome(89, 41, 11, 11));
        map.addBuilding(new NPCHome(43, 90, 14, 10));
        map.addArea(new Lake(46, 0, 7, 23));
        map.addArea(new Quarry(30, 96, 13, 4));
        map.addArea(new Quarry(57, 96, 13, 4));

        map.getAreas().forEach(area -> fillArea(map, area));
        map.getBuildings().forEach(building -> fillArea(map, building));
        for (Farm farm : map.getFarms()) {
            fillArea(map, farm.getHome());
            fillArea(map, farm.getGreenhouse());
            farm.getLakes().forEach(lake -> fillArea(map, lake));
            farm.getQuarries().forEach(quarry -> fillArea(map, quarry));
        }
        //doors for farm
        for (int i = 12; i < 17; i++) {
            map.setGameObject(i, 24, "empty");
            map.setGameObject(i + 70, 24, "empty");
            map.setGameObject(i, 75, "empty");
            map.setGameObject(i + 70, 75, "empty");
        }
        for (int i = 7; i < 12; i++) {
            map.setGameObject(29, i, "empty");
            map.setGameObject(29, i + 75, "empty");
            map.setGameObject(70, i, "empty");
            map.setGameObject(70, i + 75, "empty");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (User user : game.getPlayers()) {
            while (true) {
                int rnd = random.nextInt(1, 29);
                int rnd1 = random.nextInt(1, 24);
                int userX = user.getFarm().getX() + rnd;
                int userY = user.getFarm().getY() + rnd1;
                if (map.getGround(userX, userY).equals(Ground.SOIL)) {
                    user.setX(userX);
                    user.setY(userY);
                    break;
                }
            }
        }
        for (int i = 0; i < 70; i++) {
            int random1 = random.nextInt(0, 100);
            int random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                    Objects.equals(map.getGround(random1, random2).getRepresentation(), "SO")) {
                map.setGameObject(random1, random2, "grass");
            }
            random1 = random.nextInt(0, 100);
            random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                    Objects.equals(map.getGround(random1, random2).getRepresentation(), "SO")) {
                map.setGameObject(random1, random2, "fiber");
            }
            random1 = random.nextInt(0, 100);
            random2 = random.nextInt(0, 100);
            if (map.getGameObject(random1, random2).equals("empty") &&
                    Objects.equals(map.getGround(random1, random2).getRepresentation(), "SO")) {
                map.setGameObject(random1, random2, "stone");
            }
        }
        for (Farm farm : map.getFarms()) {
            int x = farm.getX();
            int y = farm.getY();
            for (int k = 0; k < 40; k++) {
                int random1 = random.nextInt(0, 30);
                int random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                        Objects.equals(map.getGround(x + random1, y + random2).getRepresentation(), "SO")) {
                    map.setGameObject(x + random1, y + random2, ObjectsRegistry.getRandomCrop(Season.SPRING));
                }
                random1 = random.nextInt(0, 30);
                random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                        Objects.equals(map.getGround(x + random1, y + random2).getRepresentation(), "SO")) {
                    map.setGameObject(x + random1, y + random2, ObjectsRegistry.getRandomForagingCrop(Season.SPRING));
                }
                random1 = random.nextInt(0, 30);
                random2 = random.nextInt(0, 25);
                if (map.getGameObject(x + random1, y + random2).equals("empty") &&
                        Objects.equals(map.getGround(x + random1, y + random2).getRepresentation(), "SO")) {
                    map.setGameObject(x + random1, y + random2, ObjectsRegistry.getRandomTree(Season.SPRING));
                }
            }
            for (Quarry quarry : farm.getQuarries()) {
                for (int k = 0; k < quarry.getHeight() * quarry.getWidth() / 5; k++) {
                    int random1 = random.nextInt(0, quarry.getWidth());
                    int random2 = random.nextInt(0, quarry.getHeight());
                    if (map.getGameObject(quarry.getX() + random1, quarry.getY() + random2).equals("empty")) {
                        map.setGameObject(quarry.getX() + random1, quarry.getY() + random2, ObjectsRegistry.getRandomForagingMineral());
                    }
                }
            }
        }
    }

    public static void fillArea(GameMap map, Area area) {
        for (int i = 0; i < area.getWidth(); i++) {
            for (int j = 0; j < area.getHeight(); j++) {
                map.setBuilding(i + area.getX(), j + area.getY(), area);
                map.setGround(i + area.getX(), j + area.getY(), area.getDefaultGround());
            }
        }
    }

    public static Result loadGame() {
        if (App.getCurrentUser().getCurrentGameId() == 0) return new Result(false, "You are not in a game!");
        //TODO load
        return new Result(true, "Game started!");
    }

    public static Result exitGame() {
        if (!App.getCurrentUser().equals(game.getOwner()))
            return new Result(false, "Only the starter of the game can exit the game!");
        //TODO save
        App.setIsGameStarted(false);
        App.setCurrentGame(null);
        game = null;
        return new Result(true, "Game exited!");
    }

    public static Result deleteGame() {
        game.setGameDeletion(true);
        game.increaseTurn();
        return new Result(true, "Your request to delete the game will be sent to other players! your turn skipped");
    }

    public static Result nextTurn() {
        game.increaseTurn();
        if (game.getTurn() == 0) game.getDateAndTime().nextHour();
        return new Result(true, "Your turn skipped!");
    }


    public static Result showTime() {
        return new Result(true, "It's " + game.getDateAndTime().getTime() + ":00.");
    }

    public static Result showDate() {
        return new Result(true, "It's " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDateTime() {
        return new Result(true, "It's " + game.getDateAndTime().getTime() + ":00" +
                " on " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDayOfTheWeek() {
        return new Result(true, "It's " + game.getDateAndTime().getDayOfWeek());
    }

    public static Result cheatAdvanceTime(int hours) {
        for (int i = 0; i < hours; i++) {
            game.getDateAndTime().nextHour();
            //TODO, Giah
        }
        return new Result(true, hours + "hours passed!");
    }

    public static Result cheatAdvanceDate(int days) {
        for (int i = 0; i < days; i++) {
            game.getDateAndTime().nextDay();
            //TODO, Giah
        }
        return new Result(true, days + "days passed!");
    }

    public static Result showSeason() {
        return null;
    }

    public static Result cheatThor(int x, int y) {
        return null;
    }

    public static Result showWeather() {
        return null;
    }

    public static Result forecastWeather() {
        return null;
    }

    public static Result cheatSetWeather() {
        return null;
    }

    public static Result buildGreenhouse() {
        return null;
    }

    public static Result walk(int x, int y, Scanner scanner) {
        User user = game.getCurrentPlayer();
        int startX = user.getX();
        int startY = user.getY();
        int energy = user.getEnergy();

        List<int[]> path = findPath(startX, startY, x, y);

        if (path.isEmpty()) {
            return new Result(false, "No path found to destination.");
        }

        int stepsNeeded = path.size() - 1;

        if (energy < stepsNeeded / 20) {
            System.out.println("Not enough energy to reach the destination.Wanna go?(yes / no)");
            String answer = scanner.nextLine();
            if (answer.equals("yes")) {
                user.setEnergy(0);
                user.setIsPassedOut(true);
                return new Result(false, "passed out!");
            } else if (answer.equals("no")) {
                return new Result(false, "You will stay here.");
            }
        }

        System.out.println("You need " + stepsNeeded / 20 + " energy.Wanna go?(yes / no)");
        String answer = scanner.nextLine();
        if (answer.equals("yes")) {
            user.setX(x);
            user.setY(y);
            user.increaseEnergy(- stepsNeeded / 20);

            return new Result(true, "Successfully walked to destination.");
        } else if (answer.equals("no")) {
            return new Result(false, "You will stay here.");
        }

        return new Result(false, "Invalid answer.");
    }

    public static List<int[]> findPath(int startX, int startY, int goalX, int goalY) {
        GameMap map = App.getCurrentGame().getGameMap();

        boolean[][] visited = new boolean[100][100];
        int[][][] parent = new int[100][100][2];
        int[][] gScore = new int[100][100];

        for (int i = 0; i < 100; i++) {
            Arrays.fill(gScore[i], Integer.MAX_VALUE);
        }
        gScore[startY][startX] = 0;

        PriorityQueue<int[]> openSet = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));
        openSet.add(new int[]{startY, startX, heuristic(startY, startX, goalY, goalX)});

        int[][] directions = {
                {0, -1}, {0, 1}, {-1, 0}, {1, 0},
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
        };

        boolean found = false;

        while (!openSet.isEmpty()) {
            int[] current = openSet.poll();
            int cy = current[0], cx = current[1];

            if (visited[cy][cx]) continue;
            visited[cy][cx] = true;

            if (cy == goalY && cx == goalX) {
                found = true;
                break;
            }

            for (int[] dir : directions) {
                int ny = cy + dir[0];
                int nx = cx + dir[1];

                if (ny >= 0 && ny < 100 && nx >= 0 && nx < 100 && map.getGameObject(nx, ny).isWalkable() && !map.getGround(nx, ny).equals(Ground.WATER)) {
                    int tentativeG = gScore[cy][cx] + 1;

                    if (tentativeG < gScore[ny][nx]) {
                        gScore[ny][nx] = tentativeG;
                        parent[ny][nx][0] = cy;
                        parent[ny][nx][1] = cx;
                        int fScore = tentativeG + heuristic(ny, nx, goalY, goalX);
                        openSet.add(new int[]{ny, nx, fScore});
                    }
                }
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<int[]> path = new ArrayList<>();
        int cy = goalY, cx = goalX;
        path.add(new int[]{cx, cy});

        while (cy != startY || cx != startX) {
            int py = parent[cy][cx][0];
            int px = parent[cy][cx][1];
            cy = py;
            cx = px;
            path.add(new int[]{cx, cy});
        }

        Collections.reverse(path);
        return path;
    }

    private static int heuristic(int y, int x, int goalY, int goalX) {
        int dy = Math.abs(y - goalY);
        int dx = Math.abs(x - goalX);
        return Math.max(dy, dx);
    }

    public static Result showPosition() {
        User user = game.getCurrentPlayer();
        return new Result(true, "x: " + user.getX() + " y: " + user.getY());
    }

    public static Result printMap(int x, int y, int size) {
        Tile[][] tiles = game.getGameMap().getTiles();
        if (x + size > 100 || y + size > 100) return new Result(false, "You are out of bounds!");
        System.out.print("\u001B[30m");
        boolean t = false;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Tile tile = tiles[y + i][x + j];
                t = false;
                for (User user : game.getPlayers()) {
                    if (user.getX() == j && user.getY() == i) {
                        System.out.print(tile.getGround().getColor() + "\u001B[31m" + user.getNickName().substring(0, 2).toUpperCase() + "\u001B[30m");
                        t = true;
                        break;
                    }
                }
                if (!t)
                    System.out.print(tile.getGround().getColor() + tile.getGameObject().getRepresentation().replace("u001B", "\u001B"));
            }
            out:
            System.out.println();
        }
        return new Result(true, "\u001B[0m");
    }

    public static Result helpReadingMap() {
        return null;
    }

    public static Result showEnergy() {
        return new Result(true, "You have " + game.getCurrentPlayer().getEnergy() + " energy");
    }

    public static Result cheatSetEnergy(int value) {
        game.getCurrentPlayer().setEnergy(value);
        return new Result(true, "You have " + game.getCurrentPlayer().getEnergy() + " energy now!");
    }

    public static Result cheatUnlimitedEnergy() {
        game.getCurrentPlayer().setUnlimitedEnergy();
        game.getCurrentPlayer().setEnergy(200);
        return new Result(true, "You have unlimited energy now!");
    }

    public static Result showInventory() {
        HashMap<GameObject, Integer> daraiy = game.getCurrentPlayer().getInventory().getDaraiy();
        StringBuilder inventoryList = new StringBuilder();
        for (Map.Entry<GameObject, Integer> entry : daraiy.entrySet()) {
            inventoryList.append(entry.getKey().getName() + " : " + entry.getValue()).append("\n");
        }
        return new Result(true, inventoryList.toString() + "You have " + daraiy.size() + " in inventory!");
    }

    public static Result deleteFromInventory(String itemName, int number) {
        return null;
    }

    public static Result equipTool(String toolName) {
        User user = game.getCurrentPlayer();
        Inventory inventory = user.getInventory();
        Tool selectedTool = (Tool) inventory.getGameObject(toolName);

        if (selectedTool == null) {
            return new Result(false, "Tool not found in inventory!");
        }

        user.setCurrentItem(selectedTool);

        return new Result(false, "Equipped " + toolName);
    }


    public static Result showCurrentTool() {
        User user = game.getCurrentPlayer();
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
        User user = game.getCurrentPlayer();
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
    public static Result upgradeTool(String toolName) {
        return null;
    }

    public static Result useTool(int direction) {
        return null;
    }

    public static Result showCraftInfo(String craftName) {
        return null;
    }

    public static Result plant(String seedName, int direction) {
        return null;
    }

    public static Result showPlantInfo(int x, int y) {
        return null;
    }

    public static Result fertilizePlant(String fertilizerName, int direction) {
        return null;
    }

    public static Result howMuchWaterInBucket() {
        return null;
    }

    public static Result showCraftingRecipes() {
        StringBuilder recipeList = new StringBuilder();
        for (Recipe recipe : game.getCurrentPlayer().getGainedCraftingRecipes()) {
            recipeList.append(recipe.name()).append("\n");
        }
        return new Result(true, recipeList.toString().trim());
    }

    public static Result craftItem(String itemName) {
        if (game.getCurrentPlayer().getInventory().getDaraiy().size() >= game.getCurrentPlayer().getInventory().getType().getSize()) {
            return new Result(false, "You have no space in your inventory!");
        }

        for (Recipe recipe : game.getCurrentPlayer().getGainedCraftingRecipes()) {
            if (recipe.getResult().equals(itemName)){
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    if (!game.getCurrentPlayer().getInventory().hasItem(ingredientName, requiredQuantity)) {
                        return new Result(false, "You don't have enough " + ingredientName + "!");
                    }
                }
                int energy = game.getCurrentPlayer().getEnergy();
                if(energy < 2){
                    return new Result(false, "Not enough energy!");
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    game.getCurrentPlayer().getInventory().removeFromInventory(ingredientName, requiredQuantity);
                }

                game.getCurrentPlayer().getInventory().addToInventory(recipe.getResult(), 1);
                game.getCurrentPlayer().increaseEnergy(- 2);
                return new Result(true, "You successfully crafted " + recipe.getResult() + "!");
            }
        }

        return new Result(false, "You don't have the recipe for " + itemName + "!");
    }


    public static Result placeItemOnTheGround(String itemName, int direction) {
        return null;
    }

    public static Result cheatAddItem(String itemName, int count) {
        if (game.getCurrentPlayer().getInventory().addToInventory(itemName, count)) {
            return new Result(true, "You successfully cheat added " + itemName + "!");
        }
        return new Result(false, "You don't enough space in your inventory!");
    }

    public static Result putToRefrigerator(String itemName) {
        return null;
    }

    public static Result pickFromRefrigerator(String itemName) {
        return null;
    }

    public static Result showCookingRecipes() {
        StringBuilder recipeList = new StringBuilder();
        for (Recipe recipe : game.getCurrentPlayer().getGainedCookingRecipes()) {
            recipeList.append(recipe.name()).append("\n");
        }
        return new Result(true, recipeList.toString().trim());
    }

    public static Result prepareFoodRecipe(String recipeName) {
        if (game.getCurrentPlayer().getInventory().getDaraiy().size() >= game.getCurrentPlayer().getInventory().getType().getSize()) {
            return new Result(false, "You have no space in your inventory!");
        }
        for (Recipe recipe : game.getCurrentPlayer().getGainedCookingRecipes()) {

            if (recipe.getResult().equals(recipeName)) {
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    if (!game.getCurrentPlayer().getInventory().hasItem(ingredientName, requiredQuantity)) {
                        return new Result(false, "You don't have enough " + ingredientName + "!");
                    }
                }
                int energy = game.getCurrentPlayer().getEnergy();
                if(energy < 3){
                    return new Result(false, "Not enough energy!");
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    game.getCurrentPlayer().getInventory().removeFromInventory(ingredientName, requiredQuantity);
                }
                game.getCurrentPlayer().getInventory().addToInventory(recipe.getResult(), 1);
                game.getCurrentPlayer().increaseEnergy(- 3);
                return new Result(true, "You successfully prepared " + recipe.getResult() + "!");
            }
        }
        return new Result(true, "You Don't have " + recipeName + "!");
    }

    public static Result eat(String foodName) {
        if(game.getCurrentPlayer().getInventory().hasItem(foodName, 1)) {
            game.getCurrentPlayer().getInventory().removeFromInventory(foodName, 1);
            int energy = ObjectsRegistry.create(foodName).getEnergy();
            if(energy == 0) {
                return new Result(false, "That's not a food!");
            }
            game.getCurrentPlayer().increaseEnergy(energy);
            return new Result(true, "You ate " + foodName + "!");
        }
        return new Result(false, "You don't have " + foodName + "!");
    }

    public static Result buildBuilding(String buildingName, int x, int y) {
        return null;
    }

    public static Result buyAnimal(String animalName, String givenName) {
        return null;
    }

    public static Result petAnimal(String name) {
        return null;
    }

    public static Result cheatSetFriendshipAmount(String name, int amount) {
        return null;
    }

    public static Result showAllAnimals() {
        return null;
    }

    public static Result shepherdAnimals(String animalName, int x, int y) {
        return null;
    }

    public static Result feedAnimal(String animalName) {
        return null;
    }

    public static Result showRemainingAnimalProducts() {
        return null;
    }

    public static Result collectAnimalProducts(String animalName) {
        return null;
    }

    public static Result sellAnimal(String animalName) {
        return null;
    }

    public static Result startFishing(String fishingPole) {
        return null;
    }

    public static Result useArtisan(String artisanName, String itemName) {
        return null;
    }

    public static Result showAllProducts() {
        return null;
    }

    public static Result showAllAvailableProducts() {
        return null;
    }

    public static Result purchaseProduct(String productName, int count) {
        return null;
    }

    public static Result cheatAddMoney(int money) {
        return null;
    }

    public static Result sellProduct(String productName, int count) {
        return null;
    }

    public static Result showAllFriendships() {
        return null;
    }

    public static Result talk(String username, String message) {
        return null;
    }

    public static Result showTalkHistory(String username) {
        return null;
    }

    public static Result sendGift(String username, String itemName, int amount) {
        return null;
    }

    public static Result showGiftList() {
        return null;
    }

    public static Result rateGift(int giftNumber, double rate) {
        return null;
    }

    public static Result showGiftHistory(String username) {
        return null;
    }

    public static Result hug(String username) {
        return null;
    }

    public static Result buyFlower(String username) {
        return null;
    }

    public static Result askForMarriage(String username, String ringName) {
        return null;
    }

    public static Result respondToMarriageRequest(String username, String acceptance) {
        return null;
    }

    public static Result startTrade() {
        return null;
    }

    public static Result trade(String username, String type, String itemName, int amount, int price) {
        return null;
    }

    public static Result trade(String username, String type, String itemName, int amount, String targetItemName, int targetItemAmount) {
        return null;
    }

    public static Result showTradeList() {
        return null;
    }

    public static Result respondToTradeRequest(int id, String acceptance) {
        return null;
    }

    public static Result showTradeHistory() {
        return null;
    }

    public static Result meetNPC(String npcName) {
        return null;
    }

    public static Result giveGiftToNPC(String npcName, String itemName) {
        return null;
    }

    public static Result listNPCFriendshipLevels() {
        return null;
    }

    public static Result showQuests() {
        return null;
    }

    public static Result finishQuest(int questIndex) {
        return null;
    }

}
