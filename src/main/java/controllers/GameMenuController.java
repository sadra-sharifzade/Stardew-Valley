package controllers;

import models.*;
import models.buildings.*;
import models.enums.Season;
import models.livingThing.NPC;
import models.naturalResources.*;
import models.tools.Inventory;
import models.tools.Tool;
import models.tools.WateringCan;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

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
        for (NPC npc : NPC.values()) {
            game.getNPCs().add(npc);
            game.addToUpdateByDayObjects(npc);
        }
        selectFarm(scanner);
        generateMap();
        App.setIsGameStarted(true);
        return new Result(true, "Game started!");
    }

    public static void selectFarm(Scanner scanner) {
        ArrayList<User> playerList = game.getPlayers();
        for (int i = 0; i < playerList.size(); i++) {
            System.out.println(playerList.get(i).getNickName() +
                                       ", please select a map with \"game map <number of map from 1 to 4>\"");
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
                        map.setGameObject(quarry.getX() + random1, quarry.getY() + random2,
                                          ObjectsRegistry.getRandomForagingMineral());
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
        if (game.getTurn() == 0) game.getDateAndTime().nextHour(game);
        return new Result(true, "Your turn skipped!");
    }


    public static Result showTime() {
        return new Result(true, "It's " + game.getDateAndTime().getTime() + ":00.");
    }

    public static Result showDate(){
        return new Result(true,"It's " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDateTime(){
        return new Result(true,"It's " + game.getDateAndTime().getTime() + ":00" +
                " on " + game.getDateAndTime().getDay() +
                " of " + game.getDateAndTime().getCurrentSeason());
    }

    public static Result showDayOfTheWeek(){
        return new Result(true,"It's " + game.getDateAndTime().getDayOfWeek());
    }

    public static Result cheatAdvanceTime(int hours) {
        for (int i = 0; i < hours; i++) {
            game.getDateAndTime().nextHour(game);
            //TODO, Giah
        }
        return new Result(true, hours + "hours passed!");
    }

    public static Result cheatAdvanceDate(int days) {
        for (int i = 0; i < days; i++) {
            game.getDateAndTime().nextDay(game);
            //TODO, Giah
        }
        return new Result(true, days + " hours passed!");
    }

    public static Result showSeason() {return null;}

    public static Result cheatThor(int x, int y) {return null;}

    public static Result showWeather() {return null;}

    public static Result forecastWeather() {return null;}

    public static Result cheatSetWeather() {return null;}

    public static Result buildGreenhouse() {
        User user = game.getCurrentPlayer();
        if (user.getMoney() < 1000) return new Result(false, "You don't have enough money!");
        if (!user.getInventory().hasItem("wood", 500)) return new Result(false, "You don't have enough wood!");
        user.setMoney(user.getMoney() - 1000);
        user.getInventory().removeFromInventory("wood", 500);
        Greenhouse greenhouse = user.getFarm().getGreenhouse();
        GameMap map = game.getGameMap();
        for (int i = 0; i < greenhouse.getHeight(); i++) {
            int t = greenhouse.getWidth();
            map.setGameObject(greenhouse.getX(), greenhouse.getY() + i, "fence");
            for (int j = 1; j < greenhouse.getWidth() - 1; j++) {
                if (i != greenhouse.getHeight() - 1)
                    map.setGround(greenhouse.getX() + j, greenhouse.getY() + i, Ground.PLOWED_SOIL);
                else map.setGameObject(greenhouse.getX() + j, greenhouse.getY() + i, "fence");
            }
            map.setGameObject(greenhouse.getX() + t, greenhouse.getY() + i, "fence");
        }
        for (int i = 0; i < greenhouse.getWidth(); i++)
            map.setGround(greenhouse.getX() + i, greenhouse.getY(), Ground.WATER);

        return new Result(true, "greenhouse built successfully!");
    }

    public static Result walk(int x, int y,Scanner scanner) {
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
            if(answer.equals("yes")) {
                user.setEnergy(0);
                user.setIsPassedOut(true);
                return new Result(false, "passed out!");
            }
            else if(answer.equals("no")) {
                return new Result(false, "You will stay here.");
            }
        }

        System.out.println("You need " + stepsNeeded / 20 +" energy.Wanna go?(yes / no)");
        String answer = scanner.nextLine();
        if(answer.equals("yes")) {
            user.setX(x);
            user.setY(y);
            user.setEnergy(energy - stepsNeeded / 20);

            return new Result(true, "Successfully walked to destination.");
        }
        else if(answer.equals("no")) {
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

                if (ny >= 0 && ny < 100 && nx >= 0 && nx < 100 && map.getGameObject(nx, ny).isWalkable() &&
                        !map.getGround(nx, ny).equals(Ground.WATER)) {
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
                        System.out.print(tile.getGround().getColor() + "\u001B[31m" +
                                                 user.getNickName().substring(0, 2).toUpperCase() + "\u001B[30m");
                        t = true;
                        break;
                    }
                }
                if (!t) System.out.print(tile.getGround().getColor() +
                                                 tile.getGameObject().getRepresentation().replace("u001B", "\u001B"));
            }
            out:
            System.out.println();
        }
        return new Result(true, "\u001B[0m");
    }

    public static Result helpReadingMap() {
        StringBuilder help = new StringBuilder(
                "help for reading map:\nthe map is a 100x100 grid that for print the width is 2 character and height " +
                        "is one line for each block. \nThere are 5 types of ground in our game and they are shown by " +
                        "background color:\n");
        for (Ground ground : Ground.values()) {
            help.append(ground.getColor() + ground.name().toLowerCase() + "\u001B[0m\n");
        }
        help.append("the character used for each object:\n");
        for (GameObject gameObject : ObjectsRegistry.registry.values()) {
            if (gameObject != null && !gameObject.getRepresentation().isEmpty()) help.append(
                    gameObject.getName() + ": " +
                            gameObject.getRepresentation().replaceAll("\u001B\\[\\d+m", "\u001B[0m") + "\n");
        }

        return new Result(true, help.toString());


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
        HashMap<GameObject, Integer> daraiy = App.getCurrentUser().getInventory().getDaraiy();
        for (Map.Entry<GameObject, Integer> entry : daraiy.entrySet()) {
            System.out.println(entry.getKey().getName() + " : " + entry.getValue());
        }
        return new Result(true,"You have " + daraiy.size() + " in inventory!");
    }

    public static Result deleteFromInventory(String itemName,int number) {return null;}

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
        if (toolName.equals("scythe") || toolName.equals("milk pail") || toolName.equals("shear") || toolName.contains("rod")) {
            return new Result(false, "This tool is not upgradable!");
        }

        User user = game.getCurrentPlayer();
        GameObject gameObject = user.getInventory().getGameObject(toolName);

        if (gameObject == null) {
            return new Result(false, "You don't have this tool!");
        }

        if (!user.getCurrentBuildingName().equals("Blacksmith")) {
            return new Result(false, "You must be in the Blacksmith to upgrade tools!");
        }

        if (user.hasUpgradedToolToday()) {
            return new Result(false, "You have already upgraded a tool today!");
        }

        if (!(gameObject instanceof Tool)) {
            return new Result(false, "This object is not a tool!");
        }

        return ((Tool) gameObject).upgrade(user);
    }

    public static Result useTool(int direction) {
        User user = game.getCurrentPlayer();
        GameObject gameObject = user.getCurrentItem();

        if (gameObject == null) {
            return new Result(false, "nothing in your hand!");
        }
        if (gameObject instanceof Tool){
            Tool tool = (Tool) gameObject;
            return tool.use(direction);
        }

        return new Result(false , "there is no tool in your hand!");
    }

    public static Result showCraftInfo(String craftName) {
        GameObject obj = ObjectsRegistry.create(craftName);
        if (obj instanceof Crop) {
            Crop crop = (Crop) obj;
            return new Result(true, "Name: " + crop.getName()
                    + "\nSource: " + crop.getSource()
                    + "\nStages: " + crop.getStages().stream().map(Object::toString).collect(Collectors.joining(", "))
                    + "\nTotal Harvest Time: " + crop.getTotalHarvestTime()
                    + "\nOne Time: " + crop.isOneTime()
                    + "\nRegrowth Time: " + crop.getRegrowthTime()
                    + "\nBase Sell Price: " + crop.getSellPrice()
                    + "\nIs Edible: " + (crop.getEnergy() > 0)
                    + "\nBase Energy: " + crop.getEnergy()
                    + "\nSeason:" + crop.getSeasons()
                    + "\nCan Become Giant: " + crop.isCanBecomeGiant());
        } else if (obj instanceof Tree) {
            Tree tree = (Tree) obj;
            GameObject fruit = ObjectsRegistry.create(tree.getFruit());
            return new Result(true, "Name: " + tree.getName()
                    + "\nSource: " + tree.getSource()
                    + "\nStages: 7-7-7-7"
                    + "\nTotal Harvest Time: 28"
                    + "\nFruit: " + tree.getFruit()
                    + "\nFruit Harvest Cycle: " + tree.getRegrowthTime()
                    + "\nFruit Base Sell Price: " + fruit.getSellPrice()
                    + "\nIs Fruit Edible? " + (fruit.getEnergy() > 0)
                    + "\nFruit Energy: " + fruit.getEnergy()
                    + "\nSeason: " + tree.getSeason());
        } else if (obj instanceof ForagingCrops) {
            ForagingCrops foragingCrops = (ForagingCrops) obj;
            return new Result(true, "Name: " + foragingCrops.getName()
                    + "\nSeason: " + foragingCrops.getSeason()
                    + "\nBase Sell Price: " + foragingCrops.getSellPrice()
                    + "\nEnergy: " + foragingCrops.getEnergy());
        } else if (obj instanceof ForagingTrees) {
            ForagingTrees foragingTrees = (ForagingTrees) obj;
            return new Result(true, "Name: " + foragingTrees.getName()
                    + "\nSeason: " + foragingTrees.getSeason());
        }else return new Result(false, "the entered name is not a fruit or crop name");
    }

    public static Result plant(String seedName, int direction) {
        User user = game.getCurrentPlayer();
        if (direction > 9 || direction < 1) return new Result(false, "You are out of bounds.");
        Tile tile = user.getTile(direction);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!tile.getGameObject().getName().equals("empty")) return new Result(false, "the tile is not empty.");
        if (!tile.getGround().equals(Ground.PLOWED_SOIL)) return new Result(false, "you can only plant in plowed soil");
        Seed seed = (Seed) user.getInventory().getGameObject(seedName);
        if (seed == null) {
            return new Result(false, "No " + seedName + " found in inventory.");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        user.getInventory().removeFromInventory(seedName, 1);
        String name = seed.getPlantName();
        if (seedName.equals("mixed seeds")) {
            String[] spring = {"cauliflower", "parsnip", "potato", "blue jazz", "tulip"};
            String[] summer = {"corn", "hot pepper", "radish", "wheat", "poppy", "sunflower", "summer spangle"};
            String[] fall = {"artichoke", "corn", "eggplant", "pumpkin", "sunflower", "fairy rose"};
            name = switch (game.getDateAndTime().getCurrentSeason()) {
                case Season.SPRING -> spring[random.nextInt(0, spring.length)];
                case Season.SUMMER -> summer[random.nextInt(0, summer.length)];
                case Season.FALL -> fall[random.nextInt(0, fall.length)];
                case Season.WINTER -> "powdermelon";
                default -> throw new IllegalStateException(
                        "Unexpected value: " + game.getDateAndTime().getCurrentSeason());
            };
        }
        tile.setGameObject(ObjectsRegistry.create(name));
        game.addToUpdateByDayObjects((Plantable) tile.getGameObject());
        return new Result(true, "You planted " + tile.getGameObject().getName());
    }

    public static Result showPlantInfo(int x, int y) {
        Tile tile = game.getGameMap().getTile(x, y);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!(tile.getGameObject() instanceof Plantable)) return new Result(false, "There is no plant in this tile");
        Plantable crop = (Plantable) tile.getGameObject();
        StringBuilder plant = new StringBuilder("Current Plant Data:\n");
        plant.append("Name: " + crop.getName());
        plant.append("\nRemaining time to fully grow: " + crop.getRemainingTime());
        plant.append("\ncurrent stage number (0 means fully grown): " + crop.getCurrentStage());
        plant.append("\nis watered? " + crop.isWatered());
        plant.append("\nis fertilized? " + crop.isFertilized());
        return new Result(true, plant.toString());
    }

    public static Result fertilizePlant(String fertilizerName, int direction) {
        User user = game.getCurrentPlayer();
        if (direction > 9 || direction < 1) return new Result(false, "You are out of bounds.");
        Tile tile = user.getTile(direction);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!(tile.getGameObject() instanceof Plantable)) return new Result(false, "There is no plant in this tile");
        if (!user.getInventory().hasItem(fertilizerName, 1))
            return new Result(false, "you don't have " + fertilizerName + " in your inventory");
        user.getInventory().removeFromInventory(fertilizerName, 1);
        Plantable plant = (Plantable) tile.getGameObject();
        if (fertilizerName.equals("speed-gro")) plant.growStage();
        plant.setFertilized(true);
        plant.setFertilizerName(fertilizerName);
        return new Result(true, "You fertilized " + tile.getGameObject().getName() + " by " + fertilizerName);
    }

    public static Result howMuchWaterInBucket(){
        User user = game.getCurrentPlayer();
        return new Result(true,"You have " + ((WateringCan)user.getInventory().getGameObject("watering can")).getHowMuchWater());
    }
    public static void crowAttack() {
        for (User user : game.getPlayers()) {
            Farm farm = user.getFarm();
            ArrayList<Map.Entry<Integer,Integer>> cropPositions = new ArrayList<>();
            int numCrops = 0;
            for (int i = 1; i < farm.getWidth()-1 ; i++) {
                for (int j = 1; j < farm.getHeight()-1 ; j++) {
                    if (!(game.getGameMap().getTile(farm.getX()+i, farm.getY()+j).getArea() instanceof Greenhouse)) {
                        if (game.getGameMap().getTile(farm.getX()+i, farm.getY()+j).getGameObject() instanceof Plantable) {
                            numCrops++;
                            cropPositions.add(new AbstractMap.SimpleEntry<>(farm.getX() + i, farm.getY() + j));
                        }
                    }
                }
            }
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < numCrops/16; i++) {
                if (random.nextBoolean() && random.nextBoolean()) {
                    int j = random.nextInt(0, cropPositions.size());
                    Map.Entry<Integer,Integer> cropPosition = cropPositions.get(j);
                    cropPositions.remove(j);
                    Plantable crop =(Plantable) game.getGameMap().getGameObject(farm.getX() + cropPosition.getKey(), farm.getY() + cropPosition.getValue());
                    if (crop.getRegrowthTime()!=0) crop.increaseRemainingRegrowthTime();
                    else game.getGameMap().setGameObject(farm.getX() + cropPosition.getKey(), farm.getY() + cropPosition.getValue(),"empty");
                }
            }
        }
    }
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
    public static Result useArtisan(String artisanName, String itemNames) {
        /*User user = game.getCurrentPlayer();
        Artisan artisan = null;

        for (int i = 1; i <= 9; i++) {
            if (i == 5) continue;

            Tile tile = user.getTile(i);
            if (tile != null && tile.getGameObject() instanceof Artisan) {
                Artisan found = (Artisan) tile.getGameObject();
                if (found.getName().equalsIgnoreCase(artisanName)) {
                    artisan = found;
                    break;
                }
            }
        }

        if (artisan == null) {
            return new Result(false, "This artisan doesn't exist in your farm!");
        }

        Inventory inventory = user.getInventory();

        // Check each artisan recipe
        for (Artisan.artisanItem item : artisan.getItems()) {
            boolean containsAllIngredients = true;

            for (String ingredient : item.ingredients.keySet()) {
                if (!itemNames.contains(ingredient.toLowerCase())) {
                    containsAllIngredients = false;
                    break;
                }
            }

            if (containsAllIngredients) {
                // Check if inventory has all required items
                for (Map.Entry<String, Integer> entry : item.ingredients.entrySet()) {
                    if (!inventory.hasItem(entry.getKey(), entry.getValue())) {
                        return new Result(false, "You don't have enough of: " + entry.getKey());
                    }
                }

                // Remove ingredients from inventory
                for (Map.Entry<String, Integer> entry : item.ingredients.entrySet()) {
                    inventory.removeItemFromInventory(entry.getKey(), entry.getValue());
                }

                // Add the processing item to the artisan
                artisan.addItem(item); // You may need to implement addItem()
                return new Result(true, "Started processing: " + item.outputGameObjectName);
            }
        }

        return new Result(false, "No matching recipe found with given ingredients.");*/
        return null;
    }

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
    public static Result meetNPC(String npcName) {
        User user = game.getCurrentPlayer();
        NPC npc = null;
        try {
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false, "NPC '" + npcName + "' is not a valid NPC");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (Math.abs(user.getX()-npc.getX())<2 && Math.abs(user.getY()-npc.getY())<2) {
            user.increaseNPCFriendship(npc,20);
            int rand = random.nextInt(0,4);
            switch (rand) {
                case 0-> {
                    if (game.getDateAndTime().getTime()<16) return new Result(true,npc.getDialog(0));
                    else return new Result(true,npc.getDialog(1));
                }
                case 1-> {
                    if (game.getDateAndTime().getCurrentSeason().equals(Season.SPRING)) return new Result(true,npc.getDialog(2));
                    else return new Result(true,npc.getDialog(3));
                }
                case 2 -> {
                    //TODO weather
                }
                case 3 -> {
                    if (user.getNpcFriendships().get(npc)/200<2) return  new Result(true,npc.getDialog(6));
                    else return new Result(true,npc.getDialog(8));
                }
            }
        }
        return new Result(false,"you are not beside of "+ npcName);
    }
    public static Result giveGiftToNPC(String npcName,String itemName) {
        GameObject obj = ObjectsRegistry.create(itemName);
        User user = game.getCurrentPlayer();
        NPC npc = null;
        try{
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false,"NPC '" + npcName + "' is not a valid NPC");
        }
        if (obj.getSellPrice()==0) return new Result(false,"you can't gift this item");
        if (npc.getFavorites().contains(itemName)) user.increaseNPCFriendship(npc,200);
        else user.increaseNPCFriendship(npc,50);
        return new Result(true,"you gifted "+npcName);

    }
    public static Result listNPCFriendshipLevels() {
        User user = game.getCurrentPlayer();
        StringBuilder npcs = new StringBuilder("Your npc friendships:");
        for (NPC npc : NPC.values()) {
            npcs.append("\n" + npc.name()+": "+user.getNpcFriendships().get(npc));
        }
        return new Result(true,npcs.toString());
    }
    public static Result showQuests() {
        User user = game.getCurrentPlayer();
        StringBuilder quests = new StringBuilder("Your quests:");
        int i = 0;
        for (String quest: user.getActiveQuests()){
            i++;
            NPC npc = NPC.valueOf(quest.split(" ")[0].toUpperCase());
            Map.Entry<Map.Entry<String,Integer>,Map.Entry<String,Integer>> reward = npc.getRequestsAndRewards().get(quest);
            if (reward == null) continue;
            quests.append("\n"+i+"- " + quest + ": " + reward.getKey() + "->" + reward.getValue().getKey() + ", " + reward.getValue().getValue()*user.getNpcCoefficient(npc));
        }
        return new Result(true,quests.toString());
    }
    public static Result finishQuest(int questIndex) {
        User user = game.getCurrentPlayer();
        String questName = user.getActiveQuests().get(questIndex-1);
        String npcName = questName.split(" ")[0];
        NPC npc = null;
        try {
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false, "NPC '" + npcName + "' is not a valid NPC");
        }
        if (Math.abs(user.getX()-npc.getX())<2 && Math.abs(user.getY()-npc.getY())<2) {
            Map.Entry<Map.Entry<String,Integer>,Map.Entry<String,Integer>> reward = npc.getRequestsAndRewards().get(questName);
            String requestName = reward.getKey().getKey();
            int requestValue = reward.getKey().getValue();
            String rewardName = reward.getValue().getKey();
            int rewardValue = reward.getValue().getValue();
            Inventory inventory = user.getInventory();
            if (requestName.equals("crop")) {
                for (String s:ObjectsRegistry.vegetableList){
                    if (inventory.hasItem(s,15)) {
                        inventory.removeFromInventory(s,15);
                        user.setMoney(user.getMoney()+750);
                        return new Result(true,"you finished quest \""+questName+"\"");
                    }
                }
                return new Result(false,"you don't have 15 plants in your inventory");
            }
            if (!user.getInventory().hasItem(requestName,requestValue)) return new Result(false,"You can't finish this quest");
            if (rewardName.equals("money")) user.setMoney(user.getMoney()+rewardValue);
            else if (rewardName.equals("friend")) user.increaseNPCFriendship(npc,200);
            else if (rewardName.equals("recipe")) requestValue++;//TODO add salmon dinner recipe
            else user.getInventory().addToInventory(rewardName,rewardValue*user.getNpcCoefficient(npc));
            npc.getRequestsAndRewards().remove(questName);
            return new Result(true,"you finished quest \""+questName+"\"");
        }
        return new Result(false,"you are not beside of "+ npcName);
    }

}
