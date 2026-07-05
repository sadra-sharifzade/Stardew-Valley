package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.GameView;
import com.stardewValley.client.views.MainMenuView;
import com.stardewValley.client.views.ScoreboardWindow;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Greenhouse;
import com.stardewValley.models.buildings.Shop;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.Plantable;
import com.stardewValley.models.naturalResources.Seed;
import com.stardewValley.models.naturalResources.Tree;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static com.stardewValley.client.views.GameView.hudStage;
import static com.stardewValley.client.views.GameView.showNotif;

public class ClientGameController {
    public static Game game;
    public static Player player;
    public static PlayerController playerController;
    public static MapController mapController;
    public static BuildingController buildingController;
    public static ClockController clockController;
    public static NPCController NPCController;
    public static WeatherController weatherController;

    public ClientGameController(Game game, Player player) {
        this.game = game;
        this.player = player;
        playerController = new PlayerController(game, player);
        mapController = new MapController(game, player);
        buildingController = new BuildingController(game, player);
        clockController = new ClockController(ClientGameController.game.getDateAndTime());
        NPCController = new NPCController(game, player);
        weatherController = new WeatherController(game, player);
    }


    public void update(float delta) {
        mapController.update(delta);
        playerController.update(delta);
        weatherController.update(delta);
        buildingController.update(delta);
        clockController.update(delta);
        NPCController.update(delta);
    }

    public void draw() {
        mapController.drawGround();
        buildingController.drawGreenhouses();
        mapController.drawObjects();
        playerController.draw();
        mapController.drawTrees();
        weatherController.draw();
        buildingController.draw();
        NPCController.draw();
    }

    public void changeGround(List objs) {
        String groundType = objs.get(0).toString();
        int x = (int) objs.get(1);
        int y = (int) objs.get(2);
        System.out.println(x + " " + y);
        if (groundType.equals("plowed_soil")) {
            game.getGameMap().getTile(x, y).setGround(Ground.PLOWED_SOIL);
        } else if (groundType.equals("soil")){
            game.getGameMap().getTile(x, y).setGround(Ground.SOIL);
        }
    }

    public void handleKeyPress(int keycode) {
        if (keycode == Input.Keys.V) {
            startPlayerBanVote();
        } else if (keycode == Input.Keys.Q) {
            startForceTerminate();
        } else if (keycode == Input.Keys.ENTER) {
            cheatAddItem();
        }
    }

    private void cheatAddItem() {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window cheatWindow = new Window("Cheat Item",skin);
        cheatWindow.setSize(800,600);
        cheatWindow.add(new Label("item name",skin)).pad(10);
        cheatWindow.add(new Label("amount",skin)).pad(10).row();
        TextField itemName = new TextField("", skin);
        cheatWindow.add(itemName).width(200).pad(10);
        TextField itemAmount = new TextField("", skin);
        cheatWindow.add(itemAmount).width(200).pad(10).row();
        TextButton cancel = new TextButton("Cancel", skin);
        cancel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                cheatWindow.remove();
            }
        });
        cheatWindow.add(cancel).pad(10);
        TextButton addItem = new TextButton("Add Item", skin);
        addItem.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!itemName.getText().isEmpty() && !itemAmount.getText().isEmpty()) {
                    try {
                        player.getInventory().addToInventory(itemName.getText(), Integer.parseInt(itemAmount.getText()));
                        GameClient.send("updateInventory",List.of(itemName.getText(), Integer.parseInt(itemAmount.getText())));
                        cheatWindow.remove();
                    } catch (NumberFormatException e) {

                    }
                }
            }
        });
        cheatWindow.add(addItem).pad(10);
        Table container = new Table();
        container.setFillParent(true);
        container.add(cheatWindow).size(800,600);
        hudStage.addActor(container);
    }

    private void startForceTerminate() {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window window = new Window("Force Terminate", GameAssetManager.getInstance().getSkin());
        window.pad(20);
        window.add(new Label("Are you sure you want to force terminate game?", skin)).pad(20);
        window.row();
        TextButton yes = new TextButton("Yes", skin);
        TextButton no = new TextButton("No", skin);
        yes.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("startForceTerminate", "");
                window.remove();
            }
        });
        no.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                window.remove();
            }
        });
        window.add(yes).pad(20);
        window.add(no).pad(20);
        window.pack();
        Table container = new Table();
        container.setFillParent(true);
        container.add(window);
        hudStage.addActor(container);
    }

    private void startPlayerBanVote() {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window chooseWindow = new Window("Choose Player", GameAssetManager.getInstance().getSkin());
        chooseWindow.pad(20);
        com.badlogic.gdx.scenes.scene2d.ui.List<String> players = new com.badlogic.gdx.scenes.scene2d.ui.List<>(skin);
        Array<String> playerNames = new Array<>();
        for (Player p : game.getPlayers()) {
            if (!p.getUsername().equals(player.getUsername())) {
                playerNames.add(p.getUsername());
            }
        }
        players.setItems(playerNames);
        players.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("startVote", player.getUsername() + "88888" + players.getSelected());
                chooseWindow.remove();
                players.remove();
            }
        });
        chooseWindow.add(new Label("Choose Player", skin));
        chooseWindow.row();
        chooseWindow.add(players);
        chooseWindow.pack();
        Table container = new Table();
        container.setFillParent(true);
        container.add(chooseWindow);
        hudStage.addActor(container);
    }


    public void startWalk(List<Integer> objects) {
        game.getPlayerByConnectionId(objects.get(0)).startWalking(objects.get(1));
    }

    public void stopWalking(List<Float> objects) {
        game.getPlayerByConnectionId(objects.get(0).intValue()).stopWalking(objects.get(1), objects.get(2));
    }

    public boolean touchedLeft(float x, float y) {
        return buildingController.touched(x, y) || NPCController.touchedLeft(x, y);
    }


    public void voteForExit(String value) {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window window = new Window("Vote Player", skin);
        window.pad(20);
        window.add(new Label(
            value.split("88888")[0] + " started vote for " + value.split("88888")[1] + "\nDo You agree with it?",
            skin)).pad(20);
        window.row();
        TextButton yes = new TextButton("Yes", skin);
        TextButton no = new TextButton("No", skin);
        yes.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("addPlayerVote", "");
                window.remove();
            }
        });
        no.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                window.remove();
            }
        });
        window.add(yes).pad(20);
        window.add(no).pad(20);
        window.pack();
        Table container = new Table();
        container.setFillParent(true);
        container.add(window);
        hudStage.addActor(container);
    }

    public void terminateGame() {
        Gdx.app.postRunnable(new Runnable() {
            public void run() {
                Screen screen = GameClient.getInstance().getScreen();
                GameClient.getInstance().setScreen(new MainMenuView());
                screen.dispose();
                game = null;
                player = null;
            }
        });

    }

    public void startForceTerminate(int value) {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window window = new Window("Vote Force Terminate", skin);
        window.pad(20);
        window.add(new Label(
            game.getPlayerByConnectionId(value).getUsername() + " started force terminate game. do you agree?",
            skin)).pad(20);
        window.row();
        TextButton yes = new TextButton("Yes", skin);
        TextButton no = new TextButton("No", skin);
        yes.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("addForceTerminateVote", "");
                window.remove();
            }
        });
        no.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                window.remove();
            }
        });
        window.add(yes).pad(20);
        window.add(no).pad(20);
        window.pack();
        Table container = new Table();
        container.setFillParent(true);
        container.add(window);
        hudStage.addActor(container);
    }

    public boolean touchedRight(float worldX, float worldY) {
        return NPCController.touchedRight(worldX, worldY) || PlayerController.touchedRight(worldX, worldY) || mapController.touchedRight(worldX,worldY);
    }

    public String getFormattedGameTime() {
        return ClientGameController.game.getDateAndTime().getFormattedTime();
    }

    public String getFormattedGameTime2() {
        return ClientGameController.game.getDateAndTime().getFormattedTime2();
    }

    public void addToPublicChat(String value) {
        game.addToPublicChat(value);
        if (value.contains("@" + player.getUsername())) {
            GameView.showNotif(value.split(": ")[0] + " mentioned you in public chat!");
        }
        GameView.refreshChat();
    }

    public void addToPrivateChat(String value) {
        player.addToChat(value.split(": ")[0], value.split(": ")[1], false);
        if (value.contains("@" + player.getUsername())) {
            GameView.showNotif(value.split(": ")[0] + " mentioned you in private chat!");
        }
        GameView.refreshChat();
    }

    public void addFriendship(String senderUsername, String recieverUsername, int amount) {
        Player sender = null;
        Player reciever = null;
        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(senderUsername)) {
                sender = p;
                break;
            }
        }

        for (Player p : game.getPlayers()) {
            if (p.getUsername().equals(recieverUsername)) {
                reciever = p;
                break;
            }
        }

        if (amount == -1000) {
            sender.getFriendshipWithOtherUsers().put(reciever, 0);
            reciever.getFriendshipWithOtherUsers().put(sender, 0);
            return;
        }

        sender.getFriendshipWithOtherUsers().merge(reciever, amount, Integer::sum);
        reciever.getFriendshipWithOtherUsers().merge(sender, amount, Integer::sum);

    }

    public void plant(int direction, String seedName) {
        Tile tile = player.getTile(direction);
        if (!tile.getGameObject().getName().equals("empty")) {
            showNotif("the tile is not empty.");
            return;
        }
        if (!tile.getGround().equals(Ground.PLOWED_SOIL)) {
            showNotif("you can only plant in plowed soil");
            return;
        }
        Seed seed = (Seed) player.getInventory().getGameObject(seedName);
        ThreadLocalRandom random = ThreadLocalRandom.current();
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
            showNotif("You can't plant this seed in this season out of greenhouse");
            return;
        }
        player.getInventory().removeFromInventory(seedName, 1);
        if (!player.getInventory().hasItem(seedName, 1)) player.setCurrentItem(null);
        GameClient.send("updateInventory", List.of(seedName, -1));
        tile.setGameObject((GameObject) plantObject);
        GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(), plantObject));
        game.addToUpdateByDayObjects((Plantable) tile.getGameObject());
        GameClient.send("addToUpdateByDayObjects", List.of(tile.getX(), tile.getY()));
    }

    public void watered(int x, int y) {
        GameObject obj = game.getGameMap().getGameObject(x, y);
        if (obj instanceof Crop crop) {
            crop.setWatered(true);
        } else if (obj instanceof Tree tree) {
            tree.setWatered(true);
        }
    }

    public void fertilize(String fertilizerName, int direction) {
        Tile tile = player.getTile(direction);
        if (!(tile.getGameObject() instanceof Plantable plant)) {
            showNotif("There is no plant in this tile");
            return;
        }
        if (!player.getInventory().hasItem(fertilizerName, 1)) {
            showNotif("you don't have " + fertilizerName + " in your inventory");
            return;
        }
        player.getInventory().removeFromInventory(fertilizerName, 1);
        if (fertilizerName.equals("speed-gro")) plant.growStage();
        plant.setFertilized(true);
        plant.setFertilizerName(fertilizerName);
        ((Crop)plant).getSprite().setColor(0.5f, 0.5f, 0.5f, 1f);
    }


    public void place(String name, int dir) {
        Tile tile = player.getTile(dir);
        if (!tile.getGameObject().getName().equals("empty") || !tile.getGround().equals(Ground.SOIL)) {
            GameView.showNotif("You can't place on this tile");
            return;
        }
        tile.setGameObject(ObjectsRegistry.create(name));
        GameClient.send("setGameObject", List.of(tile.getX(), tile.getY(), tile.getGameObject()));
        player.getInventory().removeFromInventory(name, 1);
        GameClient.send("updateInventory", List.of(name,-1));
        player.setShowNearbyFreeTiles(false);
        player.setCurrentItem(null);
    }

    public void updateShop(String shopName, String productName, int quantity) {
        for (Building building : game.getGameMap().getBuildings()) {
            if(building.getName().equals(shopName)) {
                Shop shop = (Shop) building;
                shop.getProducts().put(productName,quantity);
            }
        }
    }

    public void updateMoney(String playerName, int score) {
        for (Player player : game.getPlayers()) {
            if(player.getUsername().equals(playerName)) {
                player.setMoney1(score);
            }
        }

        if (GameView.scoreboardWindow != null && GameView.scoreboardWindow.isVisible()) {
            GameView.scoreboardWindow.remove(); // بستن
            GameView.scoreboardWindow = new ScoreboardWindow(GameAssetManager.getInstance().getSkin());
            hudStage.addActor(GameView.scoreboardWindow);
            GameView.scoreboardWindow.centerWindow();
            hudStage.setKeyboardFocus(GameView.scoreboardWindow);
            hudStage.setScrollFocus(GameView.scoreboardWindow);
        }
    }
}
