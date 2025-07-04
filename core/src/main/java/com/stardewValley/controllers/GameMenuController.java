package com.stardewValley.controllers;

import com.stardewValley.models.*;
import com.stardewValley.models.buildings.*;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;
import com.stardewValley.models.livingThing.Animal;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.naturalResources.*;
import com.stardewValley.models.tools.FishingPole;
import com.stardewValley.models.tools.Inventory;
import com.stardewValley.models.tools.Tool;
import com.stardewValley.models.tools.WateringCan;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class GameMenuController {
    private static Game game;

    public static boolean handleTurns(Scanner scanner) {
        /*System.out.println("Turn of " + game.getCurrentPlayer().getNickName());
        if (game.isGameDeletion()) {
            if (game.getCurrentPlayer().isAgreedToDelete()) {
                App.setIsGameStarted(false);
                for (Player player : game.getPlayers()) {
                    player.setCurrentGameId(0);
                    player.setAgreedToDelete(false);
                }
                App.setCurrentGame(null);
                game = null;
                System.out.println("\u001B[31mGame deleted! You are now in game menu.\u001B[0m");
                return false;
            } else while (true) {
                System.out.println("Do you want to delete this game? (y/n)");
                String answer = scanner.nextLine();
                if (answer.equals("y")) {
                    game.getCurrentPlayer().setAgreedToDelete(true);
                    game.increaseTurn();
                    System.out.println("You agreed to delete this game.turn skipped.");
                    return false;
                } else if (answer.equals("n")) {
                    game.getCurrentPlayer().setAgreedToDelete(false);
                    game.setGameDeletion(false);
                    for (Player player : game.getPlayers()) player.setAgreedToDelete(false);
                    System.out.println(game.getCurrentPlayer().getNickName() + " disagreed to delete this game.");
                    System.out.println(game.getCurrentPlayer().getNickName() + " continue your turn");
                    return true;
                }
            }

        }
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer.getIsPassedOut()) {
            System.out.println("you have passed out! turn skipped.");
            game.increaseTurn();
            return false;
        }
        if (game.getCurrentPlayer().isHasMessage()) {
            System.out.println("you have unread message.");
            game.getCurrentPlayer().setHasMessage(false);
        }

        if (game.getCurrentPlayer().isHasGift()) {
            System.out.println("you have new gift please rate it.");
            game.getCurrentPlayer().setHasGift(false);
        }

        if (game.getCurrentPlayer().isHasTrade()) {
            System.out.println("you have new trade request please response it.");
            game.getCurrentPlayer().setHasTrade(false);
        }

        if (game.getCurrentPlayer().isHasMarriageRequest()) {
            System.out.println("you have marriage request.");
            game.getCurrentPlayer().setHasMarriageRequest(false);
        }

        if (game.getCurrentPlayer().isHasFlower()) {
            System.out.println("you have new flower.");
            game.getCurrentPlayer().setHasFlower(false);
        }*/

        return true;
    }

    public static Result newGame(String users, Scanner scanner) {
        if (users.matches("\\s*")) return new Result(false, "user flag is empty");
        String[] players = users.trim().split("\\s+");
        if (players.length > 3) return new Result(false, "Too many players");
        if (App.getCurrentUser().getCurrentGameId() != 0) return new Result(false, "You are already in a game");
        ArrayList<Player> playerList = new ArrayList<>();
        for (String player : players) {
            Player user = App.getUser(player);
            if (user == null) return new Result(false, "User " + player + " not found");
            if (user.getCurrentGameId() != 0) return new Result(false, player + " is already in a game");
            playerList.add(user);
        }
        playerList.add(App.getCurrentUser());
        App.setCurrentGame(new Game(playerList));
        game = App.getCurrentGame();
        for (Player player : game.getPlayers()) {
            player.setCurrentGameId(game.getId());
            for (Player player1 : game.getPlayers()) {
                player1.getFriendshipWithOtherUsers().put(player, 0);
                player1.getTalkHistory().put(player, "");
                player1.getReceivedGifts().put(player, new ArrayList<>());
                player1.getGaveGifts().put(player, new ArrayList<>());
                player1.getTradesHistory().put(player, new ArrayList<>());
                player1.getActiveTrades().put(player, new ArrayList<>());
            }
        }
        game.setOwner(App.getCurrentUser());
        for (NPC npc : NPC.values()) {
            game.addToUpdateByDayObjects(npc);
        }
        selectFarm(scanner);
        generateMap();
        App.setIsGameStarted(true);
        return new Result(true, "Game started!");
    }

    public static void selectFarm(Scanner scanner) {
        ArrayList<Player> playerList = game.getPlayers();
        for (int i = 0; i < playerList.size(); i++) {
            System.out.println(playerList.get(i).getNickname() +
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

    public static Result cheatAddObject(int x, int y, String object) {
        game.getGameMap().setGameObject(x, y, object);
        return new Result(true, "cheat added");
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
        /*for (int i = 12; i < 17; i++) {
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
        }*/
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (Player player : game.getPlayers()) {
            while (true) {
                int rnd = random.nextInt(1, 29);
                int rnd1 = random.nextInt(1, 24);
                int userX = player.getFarm().getX() + rnd;
                int userY = player.getFarm().getY() + rnd1;
                if (map.getGround(userX, userY).equals(Ground.SOIL)) {
                    player.setX(userX);
                    player.setY(userY);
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
                    Crop object = ObjectsRegistry.getRandomCrop(Season.SPRING);
                    game.addToUpdateByDayObjects(object);
                    map.setGameObject(x + random1, y + random2, object);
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
                    Tree tree = ObjectsRegistry.getRandomTree(Season.SPRING);
                    game.addToUpdateByDayObjects(tree);
                    map.setGameObject(x + random1, y + random2, tree);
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
        if (!game.getCurrentPlayer().equals(game.getOwner()))
            return new Result(false, "Only the starter of the game can exit the game!");
        //TODO save
        App.setIsGameStarted(false);
        App.setCurrentGame(null);
        game = null;
        return new Result(true, "Game exited!");
    }

    public static Result deleteGame() {
        game.setGameDeletion(true);
        game.getCurrentPlayer().setAgreedToDelete(true);
        game.increaseTurn();
        return new Result(true, "Your request to delete the game will be sent to other players! your turn skipped");
    }

    public static Result nextTurn() {
        game.getCurrentPlayer().setTurnEnergy(0);
        game.increaseTurn();
        if (game.getTurn() == 0) game.getDateAndTime().nextHour(game);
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
            game.getDateAndTime().nextHour(game);
        }
        return new Result(true, hours + " hours passed!");
    }

    public static Result cheatAdvanceDate(int days) {
        for (int i = 0; i < days * 14; i++) {
            game.getDateAndTime().nextHour(game);
        }
        return new Result(true, days + " days passed!");
    }

    public static Result showSeason() {return new Result(true, "It's " + game.getDateAndTime().getCurrentSeason());}

    public static Result cheatThor(int x, int y) {
        GameMap map = game.getGameMap();
        if (map.getTile(x, y).getArea() instanceof Greenhouse)
            return new Result(true, "thor does not affect greenhouse!");
        GameObject object = map.getGameObject(x, y);
        if (object instanceof Plantable || object instanceof ForagingCrops) {
            if (object instanceof Tree) map.setGameObject(x, y, "coal");
            else map.setGameObject(x, y, "empty");
            return new Result(true, "thor struck a plant!");
        }
        return new Result(false, "thor didn't struck anything!");
    }

    public static Result showWeather() {
        return new Result(true, "It's " + game.getCurrentWeather() + " today");
    }

    public static Result forecastWeather() {return new Result(true, "It's " + game.getNextDayWeather() + " tommorrow");}

    public static Result cheatSetWeather(String weather) {
        game.setNextDayWeather(Weather.valueOf(weather.toUpperCase()));
        return new Result(true, "tomorrow's weather set to " + game.getNextDayWeather());
    }

    public static Result buildGreenhouse() {
        Player player = game.getCurrentPlayer();
        if (player.getMoney() < 1000) return new Result(false, "You don't have enough money!");
        if (!player.getInventory().hasItem("wood", 500)) return new Result(false, "You don't have enough wood!");
        player.setMoney(player.getMoney() - 1000);
        player.getInventory().removeFromInventory("wood", 500);
        Greenhouse greenhouse = player.getFarm().getGreenhouse();
        GameMap map = game.getGameMap();
        for (int i = 0; i < greenhouse.getHeight(); i++) {
            int t = greenhouse.getWidth();
            if (i != 0) {
                map.setGameObject(greenhouse.getX(), greenhouse.getY() + i, "fence");
                map.setGameObject(greenhouse.getX() + t - 1, greenhouse.getY() + i, "fence");
            }
            for (int j = 1; j < greenhouse.getWidth() - 1; j++) {
                if (i != greenhouse.getHeight() - 1)
                    map.setGround(greenhouse.getX() + j, greenhouse.getY() + i, Ground.PLOWED_SOIL);
                else map.setGameObject(greenhouse.getX() + j, greenhouse.getY() + i, "fence");
            }
        }
        for (int i = 0; i < greenhouse.getWidth(); i++)
            map.setGround(greenhouse.getX() + i, greenhouse.getY(), Ground.WATER);

        return new Result(true, "greenhouse built successfully!");
    }

    public static Result walk(int x, int y, Scanner scanner) {
        Player player = game.getCurrentPlayer();
        int startX = player.getX();
        int startY = player.getY();
        int energy = player.getEnergy();

        List<int[]> path = findPath(startX, startY, x, y);

        if (path.isEmpty()) {
            return new Result(false, "No path found to destination.");
        }

        int neededEnergy = findEnergy(path);

        if (energy < neededEnergy || player.getTurnEnergy() + neededEnergy > 50) {
            System.out.println("Not enough energy to reach the destination.Wanna go?(yes / no)");
            String answer = scanner.nextLine();
            if (answer.equals("yes")) {
                for (int i = path.size(); i > 0; i--) {
                    if(findEnergy(path.subList(0, i))<= energy){
                        player.setX(path.get(i-1)[0]);
                        player.setY(path.get(i-1)[1]);
                        break;
                    }
                }
                player.setEnergy(0);
                player.setIsPassedOut(true);
                game.increaseTurn();
                return new Result(false, "passed out!");
            } else if (answer.equals("no")) {
                return new Result(false, "You will stay here.");
            }
        }

        System.out.println("You need " + neededEnergy + " energy.Wanna go?(yes / no)");
        String answer = scanner.nextLine();
        if (answer.equals("yes")) {
            player.setX(x);
            player.setY(y);
            player.increaseEnergy(-neededEnergy);

            return new Result(true, "Successfully walked to destination.");
        } else if (answer.equals("no")) {
            return new Result(false, "You will stay here.");
        }

        return new Result(false, "Invalid answer.");
    }
    public static int findEnergy(List<int[]> path){
        int numTurns = 0;
        for (int i = 1; i < path.size()-1; i++) {
            int x1,x2,x3,y1,y2,y3;
            x1 = path.get(i-1)[0];
            y1 = path.get(i-1)[1];
            x2 = path.get(i)[0];
            y2 = path.get(i)[1];
            x3 = path.get(i+1)[0];
            y3 = path.get(i+1)[1];
            if ((x2-x1)*(y3-y2)!=(x3-x2)*(y2-y1) || ((x2 - x1) == 0 && (x3 - x2) != 0) || ((x3 - x2) == 0 && (x2 - x1) != 0)) numTurns++;
        }
        return (path.size() + 10 * numTurns)/20;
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

                if (ny >= 0 && ny < 100 && nx >= 0 && nx < 100 &&
                        map.getGameObject(nx, ny).isWalkable(game.getCurrentPlayer()) &&
                        !map.getGround(nx, ny).equals(Ground.WATER)) {
                    int tentativeG = gScore[cy][cx] + 1;
                    int dy = Math.abs(parent[cy][cx][0] - cy);
                    int dx = Math.abs(parent[cy][cx][1] - cx);
                    int dy1 = Math.abs(ny - cy);
                    int dx1 = Math.abs(nx - cx);
                    if(dx * dy != dx1 * dy1 || (dx != 0 && dx1 == 0) || (dx1 != 0 && dx == 0)) tentativeG += 10;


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

        int turnPenalty = 0;
        if(dy != 0 && dx != 0 && dx != dy) {
            turnPenalty = 1;
        }
        return Math.max(dy, dx) + 10 * turnPenalty;
    }

    public static Result showPosition() {
        Player player = game.getCurrentPlayer();
        return new Result(true, "x: " + player.getX() + " y: " + player.getY());
    }

    public static Result showMoney() {
        Player player = game.getCurrentPlayer();
        return new Result(true, "user money: " + player.getMoney());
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
                for (Player player : game.getPlayers()) {
                    if (player.getX() == j + x && player.getY() == i + y) {
                        System.out.print(tile.getGround().getColor() + "\u001B[31m" +
                                                 player.getNickname().substring(0, 2).toUpperCase() + "\u001B[30m");
                        t = true;
                        break;
                    }
                }
                if (j + x == 48 && i + y == 56)
                    System.out.print(tile.getGround().getColor() + "\u001B[31mSB\u001B[30m");
                else if (j + x == 38 && i + y == 9)
                    System.out.print(tile.getGround().getColor() + "\u001B[31mAB\u001B[30m");
                else if (j + x == 14 && i + y == 49)
                    System.out.print(tile.getGround().getColor() + "\u001B[31mHA\u001B[30m");
                else if (j + x == 85 && i + y == 45)
                    System.out.print(tile.getGround().getColor() + "\u001B[31mLE\u001B[30m");
                else if (j + x == 49 && i + y == 86)
                    System.out.print(tile.getGround().getColor() + "\u001B[31mRO\u001B[30m");
                else if (!t) System.out.print(tile.getGround().getColor() +
                                                      tile.getGameObject().getRepresentation().replace("u001B",
                                                                                                       "\u001B"));
            }
            System.out.println("\u001B[0m\u001B[30m");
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
                            gameObject.getRepresentation().replace("u001B", "\u001B").replaceAll("\u001B\\[\\d+m",
                                                                                                 "\u001B[0m") + "\n");
        }

        return new Result(true, help.toString());


    }

    public static Result showEnergy() {
        return new Result(true, "You have " + game.getCurrentPlayer().getEnergy() + " energy");
    }

    public static Result cheatSetEnergy(int value) {
        game.getCurrentPlayer().cheatSetEnergy(value);
        return new Result(true, "You have " + game.getCurrentPlayer().getEnergy() + " energy now!");
    }

    public static Result cheatUnlimitedEnergy() {
        game.getCurrentPlayer().setUnlimitedEnergy();
        game.getCurrentPlayer().cheatSetEnergy(200);
        return new Result(true, "You have unlimited energy now!");
    }

    public static Result showInventory() {
        HashMap<GameObject, Integer> daraiy = game.getCurrentPlayer().getInventory().getDaraiy();
        StringBuilder inventoryList = new StringBuilder();
        for (Map.Entry<GameObject, Integer> entry : daraiy.entrySet()) {
            inventoryList.append(entry.getKey().getName() + " : " + entry.getValue()).append("\n");
        }
        return new Result(true, inventoryList + "You have " + daraiy.size() + " items in your inventory!");
    }


    public static Result deleteFromInventory(String itemName, int number, boolean deleteAll) {
        Player player = game.getCurrentPlayer();

        Inventory inventory = player.getInventory();

        GameObject object = inventory.getGameObject(itemName);
        if (object == null) {
            return new Result(false, "this object doesn't exist in your inventory!");
        }
        if (deleteAll) number = inventory.getQuantity(itemName);
        if (!inventory.hasItem(itemName, number)) {
            return new Result(false, "you don't have this amount of object!");
        }

        int moneyGetBack = (int) (object.getSellPrice() * number * player.getTrashCan().getRefundRate());

        player.setMoney(player.getMoney() + moneyGetBack);
        inventory.removeFromInventory(itemName, number);

        return new Result(true, "item removed from inventory and get back " + moneyGetBack + " money.");
    }

    public static Result equipTool(String toolName) {
        Player player = game.getCurrentPlayer();
        Inventory inventory = player.getInventory();

        Tool selectedTool = (Tool) inventory.getGameObject(toolName);

        if (selectedTool == null) {
            return new Result(false, "Tool not found in inventory!");
        }

        player.setCurrentItem(selectedTool);

        return new Result(false, "Equipped " + toolName);
    }


    public static Result showCurrentTool() {
        Player player = game.getCurrentPlayer();
        GameObject current = player.getCurrentItem();

        if (current == null) {
            return new Result(false, "No item is currently equipped.");
        }

        if (!(current instanceof Tool tool)) {
            return new Result(false, "Current item is not a tool.");
        }

        return new Result(true, "Current equipped tool: " + tool.getName());
    }


    public static Result showAvailableTools() {
        Player player = game.getCurrentPlayer();
        Inventory inventory = player.getInventory();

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

    public static Result upgradeTool(String toolName) {
        if (toolName.equals("scythe") || toolName.equals("milk pail") || toolName.equals("shear") ||
                toolName.contains("rod")) {
            return new Result(false, "This tool is not upgradable!");
        }

        Player player = game.getCurrentPlayer();
        GameObject gameObject = player.getInventory().getGameObject(toolName);

        if (toolName.equals("trash can")) {
            return player.getTrashCan().upgrade(player);
        }

        if (gameObject == null) {
            return new Result(false, "You don't have this tool!");
        }

        if (!player.getCurrentBuildingName().equals("blacksmith")) {
            return new Result(false, "You must be in the Blacksmith to upgrade tools!");
        }

        if (player.hasUpgradedToolToday()) {
            return new Result(false, "You have already upgraded a tool today!");
        }

        if (!(gameObject instanceof Tool)) {
            return new Result(false, "This object is not a tool!");
        }

        return ((Tool) gameObject).upgrade(player);
    }

    public static Result useTool(int direction) {
        Player player = game.getCurrentPlayer();
        GameObject gameObject = player.getCurrentItem();

        if (gameObject == null) {
            return new Result(false, "nothing in your hand!");
        }
        if (gameObject instanceof Tool tool) {
            return tool.use(direction);
        }

        return new Result(false, "there is no tool in your hand!");
    }

    public static Result showCraftInfo(String craftName) {
        GameObject obj = ObjectsRegistry.create(craftName);
        if (obj instanceof Crop crop) {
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
        } else if (obj instanceof Tree tree) {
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
        } else if (obj instanceof ForagingCrops foragingCrops) {
            return new Result(true, "Name: " + foragingCrops.getName()
                    + "\nSeason: " + foragingCrops.getSeason()
                    + "\nBase Sell Price: " + foragingCrops.getSellPrice()
                    + "\nEnergy: " + foragingCrops.getEnergy());
        } else if (obj instanceof ForagingTrees foragingTrees) {
            return new Result(true, "Name: " + foragingTrees.getName()
                    + "\nSeason: " + foragingTrees.getSeason());
        } else return new Result(false, "the entered name is not a fruit or crop name");
    }

    public static Result plant(String seedName, int direction) {
        Player player = game.getCurrentPlayer();
        if (direction > 9 || direction < 1) return new Result(false, "You are out of bounds.");
        Tile tile = player.getTile(direction);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!tile.getGameObject().getName().equals("empty")) return new Result(false, "the tile is not empty.");
        if (!tile.getGround().equals(Ground.PLOWED_SOIL)) return new Result(false, "you can only plant in plowed soil");
        Seed seed = (Seed) player.getInventory().getGameObject(seedName);
        if (seed == null) {
            return new Result(false, "No " + seedName + " found in inventory.");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        player.getInventory().removeFromInventory(seedName, 1);
        String name = seed.getPlantName();
        if (seedName.equals("mixed seeds")) {
            String[] spring = {"cauliflower", "parsnip", "potato", "blue jazz", "tulip"};
            String[] summer = {"corn", "hot pepper", "radish", "wheat", "poppy", "sunflower", "summer spangle"};
            String[] fall = {"artichoke", "corn", "eggplant", "pumpkin", "sunflower", "fairy rose"};
            name = switch (game.getDateAndTime().getCurrentSeason()) {
                case SPRING -> spring[random.nextInt(0, spring.length)];
                case SUMMER -> summer[random.nextInt(0, summer.length)];
                case FALL -> fall[random.nextInt(0, fall.length)];
                case WINTER -> "powdermelon";
                default -> throw new IllegalStateException(
                        "Unexpected value: " + game.getDateAndTime().getCurrentSeason());
            };
        }
        Plantable plantObject = (Plantable) ObjectsRegistry.create(name);
        if (!plantObject.getSeasons().contains(game.getDateAndTime().getCurrentSeason()) &&
                !(tile.getArea() instanceof Greenhouse)) {
            return new Result(false, "You can't plant this seed in this season out of greenhouse");
        }
        tile.setGameObject((GameObject) plantObject);
        game.addToUpdateByDayObjects((Plantable) tile.getGameObject());
        return new Result(true, "You planted " + tile.getGameObject().getName());
    }

    public static Result showPlantInfo(int x, int y) {
        Tile tile = game.getGameMap().getTile(x, y);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!(tile.getGameObject() instanceof Plantable crop))
            return new Result(false, "There is no plant in this tile");
        String plant = "Current Plant Data:\n" + "Name: " + crop.getName() +
                "\nRemaining time to fully grow: " + crop.getRemainingTime() +
                "\ncurrent stage number (0 means fully grown): " + crop.getCurrentStage() +
                "\nis watered? " + crop.isWatered() +
                "\nis fertilized? " + crop.isFertilized();
        return new Result(true, plant);
    }

    public static Result fertilizePlant(String fertilizerName, int direction) {
        Player player = game.getCurrentPlayer();
        if (direction > 9 || direction < 1) return new Result(false, "You are out of bounds.");
        Tile tile = player.getTile(direction);
        if (tile == null) return new Result(false, "Tile not found.");
        if (!(tile.getGameObject() instanceof Plantable plant))
            return new Result(false, "There is no plant in this tile");
        if (!player.getInventory().hasItem(fertilizerName, 1))
            return new Result(false, "you don't have " + fertilizerName + " in your inventory");
        player.getInventory().removeFromInventory(fertilizerName, 1);
        if (fertilizerName.equals("speed-gro")) plant.growStage();
        plant.setFertilized(true);
        plant.setFertilizerName(fertilizerName);
        return new Result(true, "You fertilized " + tile.getGameObject().getName() + " by " + fertilizerName);
    }

    public static Result howMuchWaterInBucket() {
        Player player = game.getCurrentPlayer();
        return new Result(true, "You have " +
                ((WateringCan) player.getInventory().getGameObject("watering can")).getHowMuchWater());
    }

    public static void crowAttack() {
        for (Player player : game.getPlayers()) {
            Farm farm = player.getFarm();
            ArrayList<Map.Entry<Integer, Integer>> cropPositions = new ArrayList<>();
            int numCrops = 0;
            for (int i = 1; i < farm.getWidth() - 1; i++) {
                for (int j = 1; j < farm.getHeight() - 1; j++) {
                    if (!(game.getGameMap().getTile(farm.getX() + i,
                                                    farm.getY() + j).getArea() instanceof Greenhouse)) {
                        if (game.getGameMap().getTile(farm.getX() + i,
                                                      farm.getY() + j).getGameObject() instanceof Plantable) {
                            numCrops++;
                            cropPositions.add(new AbstractMap.SimpleEntry<>(farm.getX() + i, farm.getY() + j));
                        }
                    }
                }
            }
            ThreadLocalRandom random = ThreadLocalRandom.current();
            for (int i = 0; i < numCrops / 16; i++) {
                if (random.nextBoolean() && random.nextBoolean()) {
                    int j = random.nextInt(0, cropPositions.size());
                    Map.Entry<Integer, Integer> cropPosition = cropPositions.get(j);
                    cropPositions.remove(j);
                    Plantable crop =
                            (Plantable) game.getGameMap().getGameObject(cropPosition.getKey(), cropPosition.getValue());
                    if (crop.getRegrowthTime() != 0) crop.increaseRemainingRegrowthTime();
                    else game.getGameMap().setGameObject(cropPosition.getKey(), cropPosition.getValue(), "empty");
                }
            }
        }
    }

    public static Result showCraftingRecipes() {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access crafting");
        StringBuilder recipeList = new StringBuilder();
        for (Recipe recipe : game.getCurrentPlayer().getGainedCraftingRecipes()) {
            recipeList.append(recipe.name()).append("\n");
        }
        return new Result(true, recipeList.toString().trim());
    }

    public static Result craftItem(String itemName) {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access crafting");
        if (game.getCurrentPlayer().getInventory().getDaraiy().size() >=
                game.getCurrentPlayer().getInventory().getType().getSize()) {
            return new Result(false, "You have no space in your inventory!");
        }

        for (Recipe recipe : game.getCurrentPlayer().getGainedCraftingRecipes()) {
            if (recipe.getResult().equals(itemName)) {
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    if (!game.getCurrentPlayer().getInventory().hasItem(ingredientName, requiredQuantity)) {
                        return new Result(false, "You don't have enough " + ingredientName + "!");
                    }
                }
                int energy = game.getCurrentPlayer().getEnergy();
                if (energy < 2 || game.getCurrentPlayer().getTurnEnergy() + 2 > 50) {
                    return new Result(false, "Not enough energy! use next turn!");
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    game.getCurrentPlayer().getInventory().removeFromInventory(ingredientName, requiredQuantity);
                }

                if (!game.getCurrentPlayer().getInventory().addToInventory(recipe.getResult(), 1)) {
                    return new Result(false, "Inventory is full!");
                }
                game.getCurrentPlayer().increaseEnergy(-2);
                return new Result(true, "You successfully crafted " + recipe.getResult() + "!");
            }
        }

        return new Result(false, "You don't have the recipe for " + itemName + "!");
    }


    public static Result placeItemOnTheGround(String itemName, int direction) {
        Player player = game.getCurrentPlayer();
        itemName = itemName.toLowerCase();
        GameObject object = player.getInventory().getGameObject(itemName);
        if (object == null) return new Result(false, "you don't have a " + itemName + "!");
        if (direction < 1 || direction > 9 || direction == 5)
            return new Result(false, "the input direction is not valid!");
        Tile tile = player.getTile(direction);
        if (tile == null) return new Result(false, "the input tile is not valid!");
        if (!tile.getGameObject().getName().equals("empty")) return new Result(false, "the input tile is not empty!");

        if (object instanceof Placeable) {
            tile.setGameObject(object);
            player.getInventory().removeFromInventory(itemName, 1);
            return new Result(true, itemName + " placed successfully!");//TODO placeables
        } else if (object instanceof Artisan) {
            tile.setGameObject(object);
            player.getInventory().removeFromInventory(itemName, 1);

            return new Result(true, itemName + " placed successfully!");
        } else return new Result(false, "this item is not placeable!");
    }

    public static Result cheatAddItem(String itemName, String count) {
        int countt;
        try {
            countt = Integer.parseInt(count);
        } catch (NumberFormatException e) {
            return new Result(false, "count is not valid!");
        }
        try {
            if (game.getCurrentPlayer().getInventory().addToInventory(itemName, countt)) {
                return new Result(true, "You successfully cheat added " + itemName + "!");
            }
            return new Result(false, "You don't enough space in your inventory!");
        } catch (Exception e) {
            return new Result(false, "there is no object with name " + itemName + "!");
        }
    }

    public static Result putToRefrigerator(String itemName) {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access cooking");
        if (!player.getCurrentBuildingName().equals("home")) return new Result(false, "you are not in your home!");
        if (ObjectsRegistry.create(itemName).getEnergy() == 0) return new Result(false, "this item is not eatable!");
        player.addToRefrigerator(player.getInventory().getGameObject(itemName), player.getInventory().getQuantity(itemName));
        player.getInventory().removeFromInventory(itemName, player.getInventory().getQuantity(itemName));
        return new Result(true, "item added to refrigerator successfully!");
    }

    public static Result pickFromRefrigerator(String itemName) {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access cooking");
        if (!player.getCurrentBuildingName().equals("home")) return new Result(false, "you are not in your home!");
        if (ObjectsRegistry.create(itemName).getEnergy() == 0) return new Result(false, "this item is not eatable!");
        Map.Entry<GameObject, Integer> entry = player.getFromRefrigerator(itemName);
        if (entry == null) return new Result(false, "you don't have a " + itemName + " in your refrigerator!");
        if (!player.getInventory().addToInventory(entry.getKey(), entry.getValue()))
            return new Result(false, "inventory is full!");
        return new Result(true, "item added to inventory successfully!");
    }

    public static Result showCookingRecipes() {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access cooking");
        StringBuilder recipeList = new StringBuilder();
        for (Recipe recipe : game.getCurrentPlayer().getGainedCookingRecipes()) {
            recipeList.append(recipe.name()).append("\n");
        }
        return new Result(true, recipeList.toString().trim());
    }

    public static Result prepareFoodRecipe(String recipeName) {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equalsIgnoreCase("home"))
            return new Result(false, "You should be in your home to access cooking");
        if (game.getCurrentPlayer().getInventory().getDaraiy().size() >=
                game.getCurrentPlayer().getInventory().getType().getSize()) {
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
                if (energy < 3 || game.getCurrentPlayer().getTurnEnergy() + 3 > 50) {
                    return new Result(false, "Not enough energy! use next turn");
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    game.getCurrentPlayer().getInventory().removeFromInventory(ingredientName, requiredQuantity);
                }
                if (!game.getCurrentPlayer().getInventory().addToInventory(recipe.getResult(), 1))
                    return new Result(false, "Inventory is full!");
                game.getCurrentPlayer().increaseEnergy(-3);
                return new Result(true, "You successfully prepared " + recipe.getResult() + "!");
            }
        }
        return new Result(true, "You Don't have " + recipeName + "!");
    }

    public static Result eat(String foodName) {
        if (game.getCurrentPlayer().getInventory().hasItem(foodName, 1)) {
            game.getCurrentPlayer().getInventory().removeFromInventory(foodName, 1);
            int energy = ObjectsRegistry.create(foodName).getEnergy();
            if (energy == 0) {
                return new Result(false, "That's not a food!");
            }
            game.getCurrentPlayer().increaseEnergy(energy);
            return new Result(true, "You ate " + foodName + "!");
        }
        return new Result(false, "You don't have " + foodName + "!");
    }

    public static Result buildBuilding(String buildingName, int x, int y) {
        Player player = game.getCurrentPlayer();
        Farm farm = player.getFarm();
        buildingName = buildingName.toLowerCase();
        if (!player.getCurrentBuildingName().equals("carpenter shop"))
            return new Result(false, "You should be in carpenter shop!");
        int width, height;
        if (buildingName.equals("shipping bin")) {
            width = 1;
            height = 1;
        } else if (buildingName.equals("well")) {
            height = 3;
            width = 3;
        } else if (buildingName.contains("barn")) {
            width = 7;
            height = 4;
        } else if (buildingName.contains("coop")) {
            width = 6;
            height = 3;
        } else return new Result(false, "Invalid building name!");
        if (!(x >= farm.getX() && x + width < farm.getX() + farm.getWidth() && y >= farm.getY() &&
                y + height < farm.getY() + farm.getHeight()))
            return new Result(false, "the specified location is not in your farm!");
        Tile[][] tiles = game.getGameMap().getTiles();
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (!tiles[j + y][i + x].getGameObject().getName().equals("empty") ||
                        !(tiles[j + y][i + x].getGround().equals(Ground.SOIL) ||
                                tiles[j + y][i + x].getGround().equals(Ground.PLOWED_SOIL))) {
                    return new Result(false, "The specified location is not empty or is not soil or plowed soil");
                }
            }
        }
        GameMap map = game.getGameMap();
        if (buildingName.equals("shipping bin")) {
            if (!player.getInventory().hasItem("wood", 150)) return new Result(false, "You don't have enough wood!");
            if (player.getMoney() < 250) return new Result(false, "You don't have enough money!");
            player.setMoney(player.getMoney() - 250);
            player.getInventory().removeFromInventory("wood", 150);
            map.setGameObject(x, y, "shipping bin");
            game.addToUpdateByDayObjects((ShippingBin) map.getGameObject(x, y));
        } else if (buildingName.equals("well")) {
            if (!player.getInventory().hasItem("stone", 75)) return new Result(false, "You don't have enough stone!");
            if (player.getMoney() < 1000) return new Result(false, "You don't have enough money!");
            player.setMoney(player.getMoney() - 1000);
            player.getInventory().removeFromInventory("stone", 75);
            Lake lake = new Lake(x, y, 3, 3);
            farm.getLakes().add(lake);
            fillArea(map, lake);
        } else if (buildingName.contains("barn")) {
            int wood, stone, money;
            if (buildingName.contains("big")) {
                wood = 450;
                stone = 200;
                money = 12000;
            } else if (buildingName.contains("deluxe")) {
                wood = 550;
                stone = 300;
                money = 25000;
            } else {
                wood = 350;
                stone = 50;
                money = 6000;
            }
            if (player.getMoney() < money) return new Result(false, "You don't have enough money!");
            if (!player.getInventory().hasItem("wood", wood)) return new Result(false, "You don't have enough wood!");
            if (!player.getInventory().hasItem("stone", stone)) return new Result(false, "You don't have enough stone!");
            player.setMoney(player.getMoney() - money);
            player.getInventory().removeFromInventory("stone", stone);
            player.getInventory().removeFromInventory("wood", wood);
            Barn barn = new Barn(x, y, width, height, buildingName);
            farm.addBuilding(barn);
            fillArea(map, barn);
        } else {
            int wood, stone, money;
            if (buildingName.contains("big")) {
                wood = 400;
                stone = 150;
                money = 10000;
            } else if (buildingName.contains("deluxe")) {
                wood = 500;
                stone = 200;
                money = 20000;
            } else {
                wood = 300;
                stone = 100;
                money = 4000;
            }
            if (player.getMoney() < money) return new Result(false, "You don't have enough money!");
            if (!player.getInventory().hasItem("wood", wood)) return new Result(false, "You don't have enough wood!");
            if (!player.getInventory().hasItem("stone", stone)) return new Result(false, "You don't have enough stone!");
            player.setMoney(player.getMoney() - money);
            player.getInventory().removeFromInventory("stone", stone);
            player.getInventory().removeFromInventory("wood", wood);
            Coop coop = new Coop(x, y, width, height, buildingName);
            farm.addBuilding(coop);
            fillArea(map, coop);
        }
        return new Result(true, "You built " + buildingName + " successfully!");


    }

    public static Result buyAnimal(String animalName, String givenName) {
        Player player = game.getCurrentPlayer();
        if (!player.getCurrentBuildingName().equals("marnie ranch"))
            return new Result(false, "You should be in marnie ranch to buy animals!");
        Animal animal = new Animal(animalName, givenName, player);
        GameMap map = game.getGameMap();
        if (player.getMoney() < animal.getShopPrice()) return new Result(false, "You don't have enough money!");
        for (Building building : player.getFarm().getBuildings()) {
            if (building.getName().equals(animal.getRequiredBuilding()) &&
                    ((AnimalHolder) building).getRemainingCapacity() != 0) {
                AnimalHolder animalHolder = (AnimalHolder) building;
                animal.setX(animalHolder.getX() + animalHolder.getRemainingCapacity() / animalHolder.getCapacity());
                animal.setY(animalHolder.getY() + animalHolder.getRemainingCapacity() % animalHolder.getCapacity());
                map.setGameObject(animal.getX(), animal.getY(), animal);
                animalHolder.decreaseRemainingCapacity();
                animalHolder.addAnimal(animal);
                player.setMoney(player.getMoney() - animal.getShopPrice());
                player.addAnimal(animal);
                game.addToUpdateByDayObjects(animal);
                return new Result(true, "Animal added to your " + building.getName() + " at " + animal.getX() + "," +
                        animal.getY());
            }
        }
        return new Result(false, "you don't have required building for this animal or they are full");
    }

    public static Result petAnimal(String name) {
        Player player = game.getCurrentPlayer();
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            if (animal.getGivenName().equals(name)) {
                if (Math.abs(player.getX() - animal.getX()) > 1 || Math.abs(player.getY() - animal.getY()) > 1)
                    return new Result(false, "you are not beside this animal!");
                animal.setPetted(true);
                player.increaseAnimalFriendship(animal, 15);
                return new Result(true, "you petted " + name);
            }
        }
        return new Result(false, "you don't have a animal with this name");
    }

    public static Result cheatSetFriendshipAmount(String name, int amount) {
        Player player = game.getCurrentPlayer();
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            if (animal.getGivenName().equals(name)) {
                player.getAnimalFriendships().put(animal, amount);
                return new Result(true, "your friendship with " + name + " set to" + amount);
            }
        }
        return new Result(false, "you don't have a animal with this name");
    }

    public static Result showAllAnimals() {
        Player player = game.getCurrentPlayer();
        StringBuilder animalNames = new StringBuilder("Your animal statuses:\n");
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            animalNames.append(animal.getGivenName() + "(" + animal.getName() + ")" + ": friendship: " +
                                       player.getAnimalFriendships().get(animal) + " is petted today? " +
                                       animal.isPetted() + " is fed today? " + animal.isFed() + "\n");
        }
        return new Result(true, animalNames.toString());
    }

    public static Result shepherdAnimals(String animalName, int x, int y) {
        Player player = game.getCurrentPlayer();
        Animal animal = null;
        for (Animal animals : player.getAnimalFriendships().keySet()) {
            if (animals.getGivenName().equals(animalName)) {
                animal = animals;
            }
        }
        if (!game.getCurrentWeather().equals(Weather.SUNNY))
            return new Result(false, "you can't shepherd animals in this weather!");
        if (animal == null) return new Result(false, "you don't have a animal with this name");
        GameMap map = game.getGameMap();
        map.setGameObject(animal.getX(), animal.getY(), "empty");
        animal.setX(x);
        animal.setY(y);
        map.setGameObject(animal.getX(), animal.getY(), animal);
        animal.setFed(true);
        player.getAnimalFriendships().put(animal, player.getAnimalFriendships().get(animal) + 8);
        return new Result(true, "you shepherd " + animalName + "to location " + x + "," + y);


    }

    public static Result feedAnimal(String animalName) {
        Player player = game.getCurrentPlayer();
        if (!player.getInventory().hasItem("hay", 1)) return new Result(false, "You don't have hay!");
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            if (animal.getGivenName().equals(animalName)) {
                animal.setFed(true);
                player.increaseAnimalFriendship(animal, 15);
                player.getInventory().removeFromInventory("hay", 1);
                return new Result(true, "you fed " + animalName);
            }
        }
        return new Result(false, "you don't have a animal with this name");
    }

    public static Result showRemainingAnimalProducts() {
        Player player = game.getCurrentPlayer();
        StringBuilder animalProducts = new StringBuilder("Your animal products:\n");
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            animalProducts.append(animal.getGivenName() + ":\n");
            for (GameObject product : animal.getCurrentProductQualities().keySet()) {
                animalProducts.append(
                        product.getName() + ", Quality: " + animal.getCurrentProductQualities().get(product) + "\n");
            }
        }
        return new Result(true, animalProducts.toString());
    }

    public static Result collectAnimalProducts(String animalName) {
        Player player = game.getCurrentPlayer();
        Animal animal = null;
        for (Animal animals : player.getAnimalFriendships().keySet()) {
            if (animals.getGivenName().equals(animalName)) {
                animal = animals;
            }
        }
        if (animal == null) return new Result(false, "you don't have a animal with this name");
        if (animal.getCurrentProductQualities().isEmpty())
            return new Result(false, "this animal currently has no products");
        for (GameObject product : animal.getCurrentProductQualities().keySet()) {
            player.getInventory().addToInventory(product, 1);
            animal.getCurrentProductQualities().remove(product);
        }
        return new Result(true, "you collected " + animalName + " products");

    }

    public static Result sellAnimal(String animalName) {
        Player player = game.getCurrentPlayer();
        for (Animal animal : player.getAnimalFriendships().keySet()) {
            if (animal.getGivenName().equals(animalName)) {
                int price = (int) (animal.getShopPrice() * (
                        (double) player.getAnimalFriendships().get(animal) / 1000 + 0.3));
                player.setMoney(player.getMoney() + price);
                player.getAnimalFriendships().remove(animal);
                return new Result(true, "you sold " + animalName + " with price " + price);
            }
        }
        return new Result(false, "you don't have a animal with this name");
    }

    public static Result startFishing(String fishingPole) {
        Player player = game.getCurrentPlayer();
        Inventory inventory = player.getInventory();
        GameObject object = inventory.getGameObject(fishingPole);

        if (object == null) {
            return new Result(false, "no such item!");
        }

        if (!(object instanceof FishingPole pole)) {
            return new Result(false, "this item isn't fishing pole!");
        }

        if (!player.increaseEnergy((int) (-pole.getEnergy(player) * game.getCurrentWeather().getToolUseCoefficient())))
            return new Result(false, "you don't have enough energy! use next turn");

        boolean found = false;
        for (int i = 1; i <= 9; i++) {
            if (i == 5) continue;
            if (player.getTile(i).getGround() == Ground.WATER) {
                found = true;
            }
        }

        if (!found) {
            return new Result(false, "you are not near the water!");
        }
        player.increaseFishingExperience(5);
        return pole.use(player);
    }

    public static Result useArtisan(String artisanName, String itemNames) {
        Player player = game.getCurrentPlayer();
        itemNames = itemNames.toLowerCase();
        Artisan artisan = null;

        for (int i = 1; i <= 9; i++) {
            if (i == 5) continue;
            Tile tile = player.getTile(i);
            if (tile != null && tile.getGameObject() instanceof Artisan found) {
                if (found.getName().equalsIgnoreCase(artisanName)) {
                    artisan = found;
                    break;
                }
            }
        }

        if (artisan == null) {
            return new Result(false, "This artisan isn't around you!");
        }
        if (artisan.getOutputObject() != null) return new Result(false, "first get the current item in artisan");
        Inventory inventory = player.getInventory();
        if (artisanName.equalsIgnoreCase("fish smoker")) {
            if (!itemNames.toLowerCase().contains("coal")) return new Result(false, "you need coal for fish smoker");
            if (!inventory.hasItem("coal", 1)) return new Result(false, "you don't have a coal");
            for (String s : ObjectsRegistry.fishList) {
                if (itemNames.toLowerCase().contains(s)) {
                    if (!inventory.hasItem(s, 1)) return new Result(false, "you don't have a " + s);
                    inventory.removeFromInventory(s, 1);
                    inventory.removeFromInventory("coal", 1);
                    GameObject obj = ObjectsRegistry.create("smoked fish");
                    obj.setSellPrice(ObjectsRegistry.create(s).getSellPrice() * 2);
                    game.addToUpdateByTimeObjects(artisan);
                    artisan.setOutputObject(obj);
                    return new Result(true, "you are cooking smoked fish!");
                }
            }
            return new Result(false, "you need fish for fish smoker");
        } else if (artisanName.equalsIgnoreCase("furnace")) {
            if (!itemNames.toLowerCase().contains("coal")) return new Result(false, "you need coal for fish smoker");
            if (!inventory.hasItem("coal", 1)) return new Result(false, "you don't have a coal");
            for (String s : ObjectsRegistry.oresList) {
                if (itemNames.toLowerCase().contains(s)) {
                    if (!inventory.hasItem(s, 1)) return new Result(false, "you don't have a " + s);
                    inventory.removeFromInventory(s, 1);
                    inventory.removeFromInventory("coal", 1);
                    GameObject obj = ObjectsRegistry.create(s.split(" ")[0] + " bar");
                    obj.setSellPrice(ObjectsRegistry.create(s).getSellPrice() * 10);
                    game.addToUpdateByTimeObjects(artisan);
                    artisan.setOutputObject(obj);
                    return new Result(true, "you are getting bar!");
                }
            }
            return new Result(false, "you need fish for fish smoker");
        } else {
            for (Artisan.artisanItem item : artisan.getItems()) {
                for (String s : item.ingredients.keySet()) {
                    List<String> stringList = switch (s) {
                        case "vegetable" -> ObjectsRegistry.vegetableList;
                        case "fruit" -> ObjectsRegistry.fruitList;
                        case "mushroom" -> ObjectsRegistry.mushroomsList;
                        default -> null;
                    };
                    if (stringList != null) {
                        for (String s2 : stringList) {
                            if (itemNames.toLowerCase().contains(s2)) {
                                if (!inventory.hasItem(s2, 1)) return new Result(false, "you don't have a " + s);
                                inventory.removeFromInventory(s2, 1);
                                GameObject obj = ObjectsRegistry.create(item.outputGameObjectName);
                                obj.setSellPrice(
                                        (int) (item.sellACoefficient * ObjectsRegistry.create(s).getSellPrice()) +
                                                item.sellBCoefficient);
                                obj.setEnergy((int) (item.energyACoefficient * ObjectsRegistry.create(s).getEnergy()) +
                                                      item.energyBCoefficient);
                                artisan.setOutputObject(obj);
                                game.addToUpdateByTimeObjects(artisan);
                                return new Result(true, "you are creating a " + item.outputGameObjectName);
                            }
                        }
                    } else if (itemNames.toLowerCase().contains(s)) {
                        if (!inventory.hasItem(s, item.ingredients.get(s)))
                            return new Result(false, "you don't have enough " + s);
                        inventory.removeFromInventory(s, item.ingredients.get(s));
                        artisan.setOutputObject(ObjectsRegistry.create(item.outputGameObjectName));
                        game.addToUpdateByTimeObjects(artisan);
                        return new Result(true, "you are creating a " + item.outputGameObjectName);
                    }
                }
            }
        }
        return new Result(false, "the input objects are not for this artisan!");
    }

    public static Result getFromArtisan(String artisanName) {
        Player player = game.getCurrentPlayer();
        Artisan artisan = null;
        for (int i = 1; i <= 9; i++) {
            if (i == 5) continue;
            Tile tile = player.getTile(i);
            if (tile != null && tile.getGameObject() instanceof Artisan found) {
                if (found.getName().equalsIgnoreCase(artisanName)) {
                    artisan = found;
                    break;
                }
            }
        }

        if (artisan == null) {
            return new Result(false, "This artisan isn't around you!");
        }
        if (artisan.getOutputObject() == null) return new Result(false, "the artisan is empty");
        if (!artisan.isGettable()) return new Result(false, "the artisan item is not ready");
        if (!player.getInventory().addToInventory(artisan.getOutputObject(), 1))
            return new Result(false, "Inventory is full!");
        artisan.setGettable(false);
        String name = artisan.getOutputObject().getName();
        artisan.setOutputObject(null);
        return new Result(true, "the " + name + " is in your inventory now");

    }

    public static Result showAllProducts() {
        Building building = game.getCurrentPlayer().getCurrentBuilding();
        if (building instanceof Shop shop) {
            StringBuilder productList = new StringBuilder().append("Product List:\n");
            for (String name : shop.getProducts().keySet()) {
                productList.append(name).append(" ").append(ObjectsRegistry.create(name).getShopPrice()).append("\n");
            }
            productList.append("Recipe  List:\n");
            for (Recipe recipe : shop.getRecipes()) {
                productList.append(recipe.getResult()).append(" ")
                        .append(ObjectsRegistry.create(recipe.getResult()).getShopPrice()).append("\n");
            }
            /*switch (shop) {
                case StarDropSaloon starDropSaloon -> {
                    for (Recipe recipe : starDropSaloon.getRecipes()) {
                        productList.append(recipe.getResult()).append(" ").append("CookingRecipe").append("\n");
                    }
                }
                case PierreGeneralStore pierreGeneralStore -> {
                    for (Recipe recipe : pierreGeneralStore.getRecipes()) {
                        productList.append(recipe.getResult()).append("CraftingRecipe").append("\n");
                    }
                }
                case FishShop fishShop -> {
                    for (Recipe recipe : fishShop.getRecipes()) {
                        productList.append(recipe.getResult()).append(" ").append("CraftingRecipe").append("\n");
                    }
                }
                default -> {
                }
            }*/
            return new Result(true, productList.toString().trim());
        }
        return new Result(false, "you're not in a shop!");
    }

    public static Result showAllAvailableProducts() {
        Building building = game.getCurrentPlayer().getCurrentBuilding();
        if (building instanceof Shop shop) {
            StringBuilder productList = new StringBuilder().append("Product List:\n");
            for (String name : shop.getProducts().keySet()) {
                if (shop.getProducts().get(name) == 0) {
                    continue;
                }
                productList.append(name).append(" ").append(shop.getProducts().get(name)).append(" ").append(
                        ObjectsRegistry.create(name).getShopPrice()).append("\n");
            }
            productList.append("Recipe  List:\n");
            for (Recipe recipe : shop.getRecipes()) {
                productList.append(recipe.getResult()).append(" ")
                        .append(recipe.getShopPrice()).append("\n");
            }
            /*switch (shop) {
                case StarDropSaloon starDropSaloon -> {
                    for (Recipe recipe : starDropSaloon.getRecipes()) {
                        productList.append(recipe.getResult()).append(" ").append("CookingRecipe").append("\n");
                    }
                }
                case PierreGeneralStore pierreGeneralStore -> {
                    for (Recipe recipe : pierreGeneralStore.getRecipes()) {
                        productList.append(recipe.getResult()).append(" ").append("CraftingRecipe").append("\n");
                    }
                }
                case FishShop fishShop -> {
                    for (Recipe recipe : fishShop.getRecipes()) {
                        productList.append(recipe.getResult()).append(" ").append("CraftingRecipe").append("\n");
                    }
                }
                default -> {
                }
            }*/
            return new Result(true, productList.toString().trim());
        }
        return new Result(false, "you're not in a shop!");
    }

    public static Result purchaseProduct(String name, int count) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer.getCurrentBuilding() instanceof Shop shop) {
            if (shop.startingHour <= game.getDateAndTime().getTime() &&
                    shop.endingHour >= game.getDateAndTime().getTime()) {
                return shop.purchase(currentPlayer, name, count);
            }
            return new Result(false, "Shop is not working right now!" +
                    "it works beetween " + shop.startingHour + ":00 and " + shop.endingHour + ":00 .");
        }
        return new Result(false, "you're not in a shop!");
    }

    public static Result cheatAddMoney(int money) {
        int currentMoney = game.getCurrentPlayer().getMoney();
        currentMoney += money;
        game.getCurrentPlayer().setMoney(currentMoney);
        return new Result(true, "You have now " + currentMoney + "!");
    }

    public static Result sellProduct(String productName, int count, boolean sellAll) {
        Player player = game.getCurrentPlayer();
        boolean flag = false;
        ShippingBin shippingBin = null;
        if (sellAll) count = player.getInventory().getQuantity(productName);
        for (int i = 1; i <= 9; i++) {
            if (i == 5) continue;
            Tile tile = player.getTile(i);
            if (tile != null && tile.getGameObject().getName().equalsIgnoreCase("shipping bin")) {
                flag = true;
                shippingBin = (ShippingBin) tile.getGameObject();
            }
        }
        if (!flag) return new Result(false, "you are not near a shipping bin");
        if (!player.getInventory().hasItem(productName, 1)) return new Result(false, "you don't have any " + productName);
        if (!player.getInventory().hasItem(productName, count))
            return new Result(false, "you don't have enough " + productName);
        GameObject obj = player.getInventory().getGameObject(productName);
        if (obj.getSellPrice() == 0) return new Result(false, "this item is not sellable");
        shippingBin.addToSales(player, obj, count);
        player.getInventory().removeFromInventory(productName, count);
        return new Result(true, count + " number of " + productName + " put into shipping bin");
    }


    public static Result showAllFriendships() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Map<Player, Integer> friendships = currentPlayer.getFriendshipWithOtherUsers();
        if (friendships.isEmpty()) {
            return new Result(false, "You have no friendships.");
        }

        StringBuilder sb = new StringBuilder("Your friendships and XP levels:\n");
        for (Map.Entry<Player, Integer> entry : friendships.entrySet()) {
            if (entry.getKey().equals(currentPlayer)) continue;
            Player friend = entry.getKey();
            int level = getLevelByXp(entry.getValue());
            sb.append("- ").append(friend.getUsername()).append(": ").append(level).append(" XP\n");
        }

        return new Result(false, sb.toString());
    }

    public static int getLevelByXp(int xp) {
        if (xp >= 0 && xp < 100) return 0;
        else if (xp >= 100 && xp < 300) return 1;
        else if (xp >= 300 && xp < 600) return 2;
        else if (xp >= 600 && xp < 1000) return 3;
        else return 4;
    }

    public static Result talk(String username, String message) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Player otherPlayer = game.getUserByUsername(username);

        if (otherPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (otherPlayer.equals(currentPlayer)) return new Result(false, "you can't talk with yourself");

        if (!currentPlayer.isNearby(otherPlayer)) {
            return new Result(false, "You are not near each other.");
        }

        // Update talk history
        currentPlayer.getTalkHistory().merge(otherPlayer, "You: " + message + "\n", String::concat);
        otherPlayer.getTalkHistory().merge(currentPlayer, currentPlayer.getUsername() + ": " + message + "\n",
                                           String::concat);

        // Increase friendship XP
        currentPlayer.getFriendshipWithOtherUsers().merge(otherPlayer, 20, Integer::sum);
        otherPlayer.getFriendshipWithOtherUsers().merge(currentPlayer, 20, Integer::sum);


        otherPlayer.setHasMessage(true);
        if (otherPlayer.equals(currentPlayer.getSpouse())) {
            otherPlayer.increaseEnergy(50);
            currentPlayer.increaseEnergy(50);
        }
        return new Result(true, "Message sent.");
    }

    public static Result showTalkHistory(String username) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Player otherPlayer = game.getUserByUsername(username);

        if (otherPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (otherPlayer.equals(currentPlayer)) return new Result(false, "you can't talk with yourself");

        String history = currentPlayer.getTalkHistory().get(otherPlayer);
        if (history == null || history.isEmpty()) {
            return new Result(false, "No talk history with " + username + ".");
        }

        return new Result(true, "Talk history with " + username + ":\n" + history);
    }

    public static Result sendGift(String username, String itemName, int amount) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        // Find the target user
        Player targetPlayer = game.getUserByUsername(username);

        if (targetPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you can't give gift to yourself");
        int currentUserXP = currentPlayer.getFriendshipWithOtherUsers().getOrDefault(targetPlayer, 0);

        if (getLevelByXp(currentUserXP) < 1) {
            return new Result(false, "you must reach level 1!");
        }

        if (!currentPlayer.isNearby(targetPlayer)) {
            return new Result(false, "You must be near the user to send a gift.");
        }

        if (!currentPlayer.getInventory().hasItem(itemName, amount)) {
            return new Result(false, "You don't have enough of the item to send.");
        }

        if (!targetPlayer.getInventory().addToInventory(itemName, amount)) {
            return new Result(false, "target player's inventory doesn't have space.");
        }

        Gift gift = new Gift(itemName, amount);

        currentPlayer.getGaveGifts().computeIfAbsent(targetPlayer, k -> new ArrayList<>()).add(gift);
        targetPlayer.getReceivedGifts().computeIfAbsent(currentPlayer, k -> new ArrayList<>()).add(gift);

        currentPlayer.getInventory().removeFromInventory(itemName, amount);

        targetPlayer.setHasGift(true);
        return new Result(true, "Gift sent to " + targetPlayer.getUsername() + "!");
    }

    public static Result showGiftList() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        if (currentPlayer.getReceivedGifts().isEmpty()) {
            return new Result(false, "You have not received any gifts yet.");
        }

        StringBuilder giftList = new StringBuilder("Received Gifts:\n");
        for (Map.Entry<Player, ArrayList<Gift>> entry : currentPlayer.getReceivedGifts().entrySet()) {
            Player giver = entry.getKey();
            for (Gift gift : entry.getValue()) {
                giftList.append("ID: ").append(gift.getId()).append(" | From: ").append(giver.getUsername())
                        .append(" | ").append(gift.getName())
                        .append(" x").append(gift.getAmount())
                        .append(" | Rated: ").append(gift.getRate() > 0 ? gift.getRate() : "Not Rated")
                        .append("\n");
            }
        }

        return new Result(true, giftList.toString());
    }


    public static Result rateGift(int giftId, double rate) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        // Validate rating
        if (rate < 1 || rate > 5) {
            return new Result(false, "Rating must be between 1 and 5.");
        }

        for (Map.Entry<Player, ArrayList<Gift>> entry : currentPlayer.getReceivedGifts().entrySet()) {
            for (Gift gift : entry.getValue()) {
                if (gift.getId() == giftId) {
                    gift.setRate(rate);

                    int friendshipChange = (int) ((rate - 3) * 30 + 15);
                    Player giver = entry.getKey();

                    currentPlayer.getFriendshipWithOtherUsers().merge(giver, friendshipChange, Integer::sum);
                    giver.getFriendshipWithOtherUsers().merge(currentPlayer, friendshipChange, Integer::sum);
                    if (giver.equals(currentPlayer.getSpouse())) {
                        giver.increaseEnergy(50);
                        currentPlayer.increaseEnergy(50);
                    }
                    return new Result(true,
                                      "Gift rated successfully. Friendship adjusted by " + friendshipChange + ".");
                }
            }
        }

        return new Result(false, "Gift with ID " + giftId + " not found.");
    }

    public static Result showGiftHistory(String username) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Player targetPlayer = game.getUserByUsername(username);
        if (targetPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you couldn't give gift to yourself");

        if (currentPlayer.getReceivedGifts().isEmpty() && currentPlayer.getGaveGifts().isEmpty()) {
            return new Result(true, targetPlayer.getUsername() + " has no gift history.");
        }

        StringBuilder giftHistory = new StringBuilder("Gift History with " + targetPlayer.getUsername() + ":\n");

        if (!currentPlayer.getReceivedGifts().isEmpty()) {
            giftHistory.append("Received Gifts:\n");
            for (Map.Entry<Player, ArrayList<Gift>> entry : currentPlayer.getReceivedGifts().entrySet()) {
                Player giver = entry.getKey();
                for (Gift gift : entry.getValue()) {
                    giftHistory.append(giver.getUsername())
                            .append(": ").append(gift.getName())
                            .append(" x").append(gift.getAmount())
                            .append(" [ID: ").append(gift.getId()).append("]")
                            .append(" Rated: ").append(gift.getRate() > 0 ? gift.getRate() : "Not Rated")
                            .append("\n");
                }
            }
        }

        if (!currentPlayer.getGaveGifts().isEmpty()) {
            giftHistory.append("Given Gifts:\n");
            for (Map.Entry<Player, ArrayList<Gift>> entry : currentPlayer.getGaveGifts().entrySet()) {
                Player receiver = entry.getKey();
                for (Gift gift : entry.getValue()) {
                    giftHistory.append(receiver.getUsername())
                            .append(": ").append(gift.getName())
                            .append(" x").append(gift.getAmount())
                            .append(" [ID: ").append(gift.getId()).append("]")
                            .append("\n");
                }
            }
        }

        return new Result(true, giftHistory.toString());
    }


    public static Result hug(String username) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Player targetPlayer = game.getUserByUsername(username);
        if (targetPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you can't hug yourself");

        if (!currentPlayer.isNearby(targetPlayer)) {
            return new Result(false, "You must be near the user to hug.");
        }
        int currentUserXP = currentPlayer.getFriendshipWithOtherUsers().getOrDefault(targetPlayer, 0);

        if (getLevelByXp(currentUserXP) < 2) {
            return new Result(false, "you must reach level 2!");
        }

        currentPlayer.getFriendshipWithOtherUsers().merge(targetPlayer, 60, Integer::sum);
        targetPlayer.getFriendshipWithOtherUsers().merge(currentPlayer, 60, Integer::sum);
        if (targetPlayer.equals(currentPlayer.getSpouse())) {
            targetPlayer.increaseEnergy(50);
            currentPlayer.increaseEnergy(50);
        }
        return new Result(true,
                          "You hugged " + targetPlayer.getUsername() + " and friendship increased by 60 XP for both.");
    }


    public static Result buyFlower(String username) {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) {
            return new Result(false, "No user is currently logged in.");
        }

        Player targetPlayer = game.getUserByUsername(username);
        if (targetPlayer == null) {
            return new Result(false, "User not found.");
        }
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you can't give flower to yourself");

        if (!currentPlayer.isNearby(targetPlayer)) {
            return new Result(false, "You must be near the user to send a flower.");
        }

        if (!currentPlayer.getInventory().hasItem("flower", 1)) {
            return new Result(false, "You don't have a flower to send.");
        }

        if (!targetPlayer.getInventory().addToInventory("flower", 1)) {
            return new Result(false, "Target user's inventory is full.");
        }

        currentPlayer.getInventory().removeFromInventory("flower", 1);
        targetPlayer.setHasFlower(true);

        currentPlayer.getSentFlowers().add(targetPlayer);

        int currentXP = currentPlayer.getFriendshipWithOtherUsers().getOrDefault(targetPlayer, 0);
        int targetXP = targetPlayer.getFriendshipWithOtherUsers().getOrDefault(currentPlayer, 0);

        if (getLevelByXp(currentXP) == 2 && getLevelByXp(targetXP) == 2) {
            if (targetPlayer.getSentFlowers().contains(currentPlayer)) {
                currentPlayer.getFriendshipWithOtherUsers().put(targetPlayer, 600);
                targetPlayer.getFriendshipWithOtherUsers().put(currentPlayer, 600);
                if (targetPlayer.equals(currentPlayer.getSpouse())) {
                    targetPlayer.increaseEnergy(50);
                    currentPlayer.increaseEnergy(50);
                }
                return new Result(true, "You and " + targetPlayer.getUsername() +
                        " exchanged flowers! Friendship upgraded to level 3.");
            }
        }
        if (targetPlayer.equals(currentPlayer.getSpouse())) {
            targetPlayer.increaseEnergy(50);
            currentPlayer.increaseEnergy(50);
        }
        return new Result(true, "Flower sent to " + targetPlayer.getUsername() + ".");
    }


    public static Result askForMarriage(String username, String ringName) {
        Player sender = game.getCurrentPlayer();
        Player receiver = game.getUserByUsername(username);

        if (receiver == null) {
            return new Result(false, "Target user not found.");
        }

        if (sender.equals(receiver)) {
            return new Result(false, "You cannot marry yourself.");
        }

        int friendshipLevel = getLevelByXp(sender.getFriendshipWithOtherUsers().getOrDefault(receiver, 0));
        if (friendshipLevel < 3) {
            return new Result(false, "You must reach friendship level 3 to propose marriage.");
        }

        if (!sender.isNearby(receiver)) {
            return new Result(false, "You must be near the user to propose marriage.");
        }

        if (sender.isMale() == receiver.isMale() || !sender.isMale()) {
            return new Result(false, "Marriage is only allowed between players of opposite genders.");
        }

        if (!sender.getInventory().hasItem(ringName, 1)) {
            return new Result(false, "You do not own the required ring.");
        }

        if (sender.getSpouse() != null || receiver.getSpouse() != null) {
            return new Result(false, "One of the users is already married.");
        }

        receiver.setHasMarriageRequest(true);
        receiver.setPendingMarriageRequest(sender, ringName);

        return new Result(true, "Marriage request sent to " + receiver.getUsername() + ".");
    }

    public static Result respondToMarriageRequest(String username, String acceptance) {
        Player receiver = game.getCurrentPlayer();
        Player sender = game.getUserByUsername(username);

        if (sender == null) {
            return new Result(false, "Sender user not found.");
        }

        String ringName = receiver.getPendingMarriageRequest(sender);
        if (ringName == null) {
            return new Result(false, "No pending marriage request from this user.");
        }

        if (acceptance.equalsIgnoreCase("–accept") || acceptance.equalsIgnoreCase("--accept")) {
            // Remove ring from sender
            if (!sender.getInventory().hasItem(ringName, 1)) {
                return new Result(false, "Sender no longer has the ring.");
            }

            sender.getInventory().removeFromInventory(ringName, 1);

            if (!receiver.getInventory().addToInventory(ringName, 1))
                return new Result(false, "Inventory of reciever is full!");

            sender.setSpouse(receiver);
            receiver.setSpouse(sender);

            sender.getFriendshipWithOtherUsers().put(receiver, 1000);
            receiver.getFriendshipWithOtherUsers().put(sender, 1000);

            int totalCoins = sender.getMoney() + receiver.getMoney();
            sender.setMoney(totalCoins);
            receiver.setMoney(totalCoins);
            receiver.clearMarriageRequest(sender);
            if (receiver.equals(sender.getSpouse())) {
                receiver.increaseEnergy(50);
                sender.increaseEnergy(50);
            }
            return new Result(true, "You are now married to " + sender.getUsername() + "!");
        } else if (acceptance.equalsIgnoreCase("–reject") || acceptance.equalsIgnoreCase("--reject")) {

            sender.getFriendshipWithOtherUsers().put(receiver, 0);
            receiver.getFriendshipWithOtherUsers().put(sender, 0);

            sender.setEnergy(100);

            receiver.clearMarriageRequest(sender);

            return new Result(true, "You rejected the marriage request. Friendship level reset.");
        }

        return new Result(false, "Invalid response. Use –accept or –reject.");
    }

    public static Result startTrade() {
        List<Player> players = game.getPlayers();
        Player currentPlayer = game.getCurrentPlayer();

        if (players == null || players.size() <= 1) {
            return new Result(false, "No other players available for trade.");
        }

        StringBuilder sb = new StringBuilder("Available players for trade:\n");

        for (Player player : players) {
            if (!player.equals(currentPlayer)) {
                sb.append("- ").append(player.getUsername()).append("\n");
            }
        }

        return new Result(true, sb.toString().trim());
    }


    public static Result trade(String username, String type, String itemName, int amount, int price) {
        Player currentPlayer = game.getCurrentPlayer();
        Player targetPlayer = game.getUserByUsername(username);
        if (currentPlayer == null || targetPlayer == null) return new Result(false, "Invalid user.");
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you can't trade with yourself");

        if (amount <= 0 || price <= 0) return new Result(false, "Invalid amount or price.");

        GameObject item = currentPlayer.getInventory().getGameObject(itemName);
        if (item == null || !currentPlayer.getInventory().hasItem(itemName, amount)) {
            return new Result(false, "You don't have enough of the item.");
        }

        boolean isOffer = type.equals("offer");

        Trade trade = new Trade(
                isOffer,
                currentPlayer,
                targetPlayer,
                item,
                amount,
                price,
                null,
                null
        );

        currentPlayer.getTradesHistory().computeIfAbsent(targetPlayer, k -> new ArrayList<>()).add(trade);
        targetPlayer.getTradesHistory().computeIfAbsent(currentPlayer, k -> new ArrayList<>()).add(trade);
        targetPlayer.getActiveTrades().computeIfAbsent(currentPlayer, k -> new ArrayList<>()).add(trade);
        currentPlayer.getActiveTrades().computeIfAbsent(targetPlayer, k -> new ArrayList<>()).add(trade);
        targetPlayer.setHasTrade(true);
        return new Result(true, "Trade sent to " + targetPlayer.getUsername());
    }

    public static Result trade(String username, String type, String itemName, int amount, String targetItemName,
                               int targetItemAmount) {
        Player currentPlayer = game.getCurrentPlayer();
        Player targetPlayer = game.getUserByUsername(username);

        if (currentPlayer == null || targetPlayer == null) return new Result(false, "Invalid user.");
        if (targetPlayer.equals(currentPlayer)) return new Result(false, "you can't trade with yourself");

        if (amount <= 0 || targetItemAmount <= 0) return new Result(false, "Invalid item amounts.");

        GameObject item = currentPlayer.getInventory().getGameObject(itemName);
        GameObject targetItem = targetPlayer.getInventory().getGameObject(targetItemName);

        if (item == null || targetItem == null || !currentPlayer.getInventory().hasItem(itemName, amount)) {
            return new Result(false, "You don't have the item or amount.");
        }

        if (item.equals(targetItem)) return new Result(false, "Cannot trade item for itself.");

        boolean isOffer = type.equals("offer");

        Trade trade = new Trade(
                isOffer,
                currentPlayer,
                targetPlayer,
                item,
                amount,
                null,
                targetItem,
                targetItemAmount
        );

        currentPlayer.getTradesHistory().computeIfAbsent(targetPlayer, k -> new ArrayList<>()).add(trade);
        targetPlayer.getActiveTrades().computeIfAbsent(currentPlayer, k -> new ArrayList<>()).add(trade);
        targetPlayer.setHasTrade(true);

        return new Result(true, "Trade sent to " + targetPlayer.getUsername());
    }

    public static Result showTradeList() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) return new Result(false, "No user is currently logged in.");

        StringBuilder sb = new StringBuilder("Trade Requests:\n");
        HashMap<Player, ArrayList<Trade>> incomingTrades = currentPlayer.getActiveTrades();

        for (Map.Entry<Player, ArrayList<Trade>> entry : incomingTrades.entrySet()) {
            for (Trade t : entry.getValue()) {
                if (t.getStatus().equals("pending")) {
                    sb.append(t).append("\n");
                }
            }
        }

        return new Result(true, sb.toString());
    }

    public static Result respondToTradeRequest(int id, String response) {
        Player currentPlayer = game.getCurrentPlayer();

        for (Map.Entry<Player, ArrayList<Trade>> entry : currentPlayer.getActiveTrades().entrySet()) {
            for (Trade trade : entry.getValue()) {
                if (trade.getId() == id && trade.getStatus().equals("pending")) {
                    if (response.equals("--accept")) {
                        boolean success = completeTrade(currentPlayer, entry.getKey(), trade);
                        if (success) {
                            trade.accept();
                            increaseFriendship(currentPlayer, entry.getKey());
                            if (entry.getKey().equals(currentPlayer.getSpouse())) {
                                entry.getKey().increaseEnergy(50);
                                currentPlayer.increaseEnergy(50);
                            }
                            return new Result(true, "Trade accepted.");
                        } else {
                            return new Result(false, "Not enough items/money to complete trade.");
                        }
                    } else if (response.equals("--reject")) {
                        trade.reject();
                        decreaseFriendship(currentPlayer, entry.getKey());
                        return new Result(false, "Trade rejected.");
                    }
                }
            }
        }

        return new Result(false, "Trade ID not found.");
    }

    private static boolean completeTrade(Player receiver, Player sender, Trade trade) {
        if (trade.isMoneyTrade()) {
            // Item for money
            if (receiver.getMoney() < trade.getPrice()) return false;
            if (!sender.getInventory().hasItem(trade.getItem().getName(), trade.getAmount())) return false;

            sender.getInventory().removeFromInventory(trade.getItem().getName(), trade.getAmount());
            receiver.getInventory().addToInventory(trade.getItem().getName(), trade.getAmount());

            receiver.setMoney(receiver.getMoney() - trade.getPrice());
            sender.setMoney(sender.getMoney() + trade.getPrice());

            return true;
        } else if (trade.isItemToItemTrade()) {
            // Item-for-item
            if (!receiver.getInventory().hasItem(trade.getTargetItem().getName(), trade.getTargetAmount()))
                return false;
            if (!sender.getInventory().hasItem(trade.getItem().getName(), trade.getAmount())) return false;

            sender.getInventory().removeFromInventory(trade.getItem().getName(), trade.getAmount());
            receiver.getInventory().addToInventory(trade.getItem().getName(), trade.getAmount());

            receiver.getInventory().removeFromInventory(trade.getTargetItem().getName(), trade.getTargetAmount());
            sender.getInventory().addToInventory(trade.getTargetItem().getName(), trade.getTargetAmount());

            return true;
        }

        return false;
    }

    private static void increaseFriendship(Player a, Player b) {
        a.getFriendshipWithOtherUsers().merge(b, 5, Integer::sum);
        b.getFriendshipWithOtherUsers().merge(a, 5, Integer::sum);
    }

    private static void decreaseFriendship(Player a, Player b) {
        a.getFriendshipWithOtherUsers().merge(b, -3, Integer::sum);
        b.getFriendshipWithOtherUsers().merge(a, -3, Integer::sum);
    }


    public static Result showTradeHistory() {
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer == null) return new Result(false, "No user is currently logged in.");

        StringBuilder sb = new StringBuilder("Your trade history:\n");

        for (Map.Entry<Player, ArrayList<Trade>> entry : currentPlayer.getTradesHistory().entrySet()) {
            for (Trade trade : entry.getValue()) {
                sb.append(trade.toString()).append("\n");
            }
        }

        return new Result(true, sb.toString());
    }


    public static Result meetNPC(String npcName) {
        Player player = game.getCurrentPlayer();
        NPC npc = null;
        try {
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false, "NPC '" + npcName + "' is not a valid NPC");
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (Math.abs(player.getX() - npc.getX()) < 2 && Math.abs(player.getY() - npc.getY()) < 2) {
            player.increaseNPCFriendship(npc, 20);
            int rand = random.nextInt(0, 4);
            switch (rand) {
                case 0 -> {
                    if (game.getDateAndTime().getTime() < 16) return new Result(true, npc.getDialog(0));
                    else return new Result(true, npc.getDialog(1));
                }
                case 1 -> {
                    if (game.getDateAndTime().getCurrentSeason().equals(Season.SPRING))
                        return new Result(true, npc.getDialog(2));
                    else return new Result(true, npc.getDialog(3));
                }
                case 2 -> {
                    if (game.getCurrentWeather().equals(Weather.SUNNY)) return new Result(true, npc.getDialog(4));
                    else return new Result(true, npc.getDialog(5));
                }
                case 3 -> {
                    if (player.getNpcFriendships().get(npc) / 200 < 2) return new Result(true, npc.getDialog(6));
                    else return new Result(true, npc.getDialog(7));
                }
            }
        }
        return new Result(false, "you are not near " + npcName);
    }

    public static Result giveGiftToNPC(String npcName, String itemName) {
        GameObject obj = ObjectsRegistry.create(itemName);
        Player player = game.getCurrentPlayer();
        NPC npc = null;
        try {
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false, "NPC '" + npcName + "' is not a valid NPC");
        }
        if (obj.getSellPrice() == 0) return new Result(false, "you can't gift this item");
        if (npc.getFavorites().contains(itemName)) player.increaseNPCFriendship(npc, 200);
        else player.increaseNPCFriendship(npc, 50);
        player.getInventory().removeFromInventory(obj.getName(), 1);
        return new Result(true, "you gifted " + npcName);

    }

    public static Result listNPCFriendshipLevels() {
        Player player = game.getCurrentPlayer();
        StringBuilder npcs = new StringBuilder("Your npc friendships:");
        for (NPC npc : NPC.values()) {
            npcs.append("\n" + npc.name() + ": " + player.getNpcFriendships().get(npc));
        }
        return new Result(true, npcs.toString());
    }

    public static Result showQuests() {
        Player player = game.getCurrentPlayer();
        StringBuilder quests = new StringBuilder("Your quests:");
        int i = 0;
        for (String quest : player.getActiveQuests()) {
            i++;
            NPC npc = NPC.valueOf(quest.split(" ")[0].toUpperCase());
            Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>> reward =
                    npc.getRequestsAndRewards().get(quest);
            if (reward == null) continue;
            quests.append("\n" + i + "- " + quest + ": " + reward.getKey() + "->" + reward.getValue().getKey() + ", " +
                                  reward.getValue().getValue() * player.getNpcCoefficient(npc));
        }
        return new Result(true, quests.toString());
    }

    public static Result finishQuest(int questIndex) {
        Player player = game.getCurrentPlayer();
        String questName = null;
        try {
            questName = player.getActiveQuests().get(questIndex - 1);
        } catch (Exception e) {
            return new Result(false, "incorrect quest index");
        }
        String npcName = questName.split(" ")[0];
        NPC npc = null;
        try {
            npc = NPC.valueOf(npcName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return new Result(false, "NPC '" + npcName + "' is not a valid NPC");
        }
        if (Math.abs(player.getX() - npc.getX()) < 2 && Math.abs(player.getY() - npc.getY()) < 2) {
            Map.Entry<Map.Entry<String, Integer>, Map.Entry<String, Integer>> reward =
                    npc.getRequestsAndRewards().get(questName);
            String requestName = reward.getKey().getKey();
            int requestValue = reward.getKey().getValue();
            String rewardName = reward.getValue().getKey();
            int rewardValue = reward.getValue().getValue();
            Inventory inventory = player.getInventory();
            if (requestName.equals("crop")) {
                for (String s : ObjectsRegistry.vegetableList) {
                    if (inventory.hasItem(s, 15)) {
                        inventory.removeFromInventory(s, 15);
                        player.setMoney(player.getMoney() + 750);
                        return new Result(true, "you finished quest \"" + questName + "\"");
                    }
                }
                return new Result(false, "you don't have 15 plants in your inventory");
            }
            if (!player.getInventory().hasItem(requestName, requestValue))
                return new Result(false, "You can't finish this quest");
            player.getInventory().removeFromInventory(requestName, requestValue);
            if (rewardName.equals("money"))
                player.setMoney(player.getMoney() + (rewardValue * player.getNpcCoefficient(npc)));
            else if (rewardName.equals("friend")) player.increaseNPCFriendship(npc, 200);
            else if (rewardName.equals("recipe")) player.getGainedCookingRecipes().add(Recipe.SALMON_DINNER);
            else if (!player.getInventory().addToInventory(rewardName, rewardValue * player.getNpcCoefficient(npc)))
                return new Result(false, "Inventory is full!");
            npc.getRequestsAndRewards().remove(questName);
            return new Result(true, "you finished quest \"" + questName + "\"");
        }
        return new Result(false, "you are not beside of " + npcName);
    }

    public static Result showFriendshipWithUser(String username) {
        return new Result(true, "friendship with " + username + ": " +
                game.getCurrentPlayer().getFriendshipWithUser(username));
    }

    public static Result cheatSetFriendshipWithUser(String username, int amount) {
        game.getCurrentPlayer().setFriendshipWithUser(username, amount);
        App.getUser(username).setFriendshipWithUser(game.getCurrentPlayer().getUsername(), amount);
        return new Result(true, "friendship with " + username + " set to " + amount);
    }

    public static Result printAround(int number) {
        Player player = game.getCurrentPlayer();
        return printMap(player.getX() - number, player.getY() - number, 2 * number + 1);
    }

    public static Result buildingLocations() {
        StringBuilder locations = new StringBuilder("locations:\n");
        for (Building building : game.getGameMap().getBuildings()) {
            locations.append(building.getName() + ": " + building.getX() + "," + building.getY() + "\n");
        }
        return new Result(true, locations.toString());
    }

    public static Result goToBuilding(String name, Scanner scanner) {
        for (Building building : game.getGameMap().getBuildings()) {
            if (building.getName().equals(name)) {
                return walk(building.getX(), building.getY(), scanner);
            }
        }
        return new Result(false, "No building found");
    }

    public static Result emptyArea(int x, int y, int width, int height) {
        GameMap map = game.getGameMap();
        for (int i = x; i < x + width; i++) {
            for (int j = y; j < y + height; j++) {
                map.setGameObject(i, j, "empty");
            }
        }
        return new Result(true, "emptied!");
    }

    public static Result showExperience(String experience) {
        Player player = game.getCurrentPlayer();
        return new Result(true, experience + " experience is: " + switch (experience) {
            case "farming" -> player.getFarmExperience();
            case "fishing" -> player.getFishingExperience();
            case "foraging" -> player.getNatureExperience();
            case "mining" -> player.getMineExperience();
            default -> "";
        });
    }

    public static Result setExperience(String experience, int amount) {
        Player player = game.getCurrentPlayer();
        switch (experience) {
            case "farming" -> player.increaseFarmExperience(amount);
            case "fishing" -> player.increaseFishingExperience(amount);
            case "foraging" -> player.increaseForagingExperience(amount);
            case "mining" -> player.increaseMiningExperience(amount);
        }
        return new Result(true, experience + " experience set to " + amount);
    }

    public static Result goToNPC(String name, Scanner scanner) {
        for (NPC npc : NPC.values()) {
            if (npc.getName().equalsIgnoreCase(name)) {
                return walk(npc.getX() - 1, npc.getY(), scanner);
            }
        }
        return new Result(false, "No NPC found");
    }
}
