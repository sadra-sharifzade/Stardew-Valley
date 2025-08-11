package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.naturalResources.Tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.stardewValley.client.views.GameView.*;


public class MapController {
    public static Game game;
    public static Player player;
    public static int TILE_SIZE = 64;
    public static ArrayList<Harvest> harvests = new ArrayList<>();

    public MapController(Game game, Player player) {
        MapController.game = game;
        MapController.player = player;
    }

    public static void startHarvestAnimation(int x, int y) {
        harvests.add(new Harvest(x, y));
    }

    public void update(float delta) {
        harvests.removeIf(harvest -> harvest.update(delta));
    }

    public void drawGround() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                Sprite groundSprite = tile.getGround().getSprite();
                groundSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                groundSprite.draw(batch);
            }
        }
    }

    public void drawObjects() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                if (!tile.getGameObject().getName().equals("empty") && !(tile.getGameObject() instanceof Tree)) {
                    Sprite objectSprite = tile.getGameObject().getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.draw(batch);
                }
            }
        }
        for (Harvest harvest : harvests) {
            harvest.getSprite().draw(batch);
        }
    }

    public void drawTrees() {
        for (int y = 99; y >= 0; y--) {
            for (int x = 0; x < 100; x++) {
                Tile tile = game.getGameMap().getTile(x, y);
                if (tile.getGameObject() instanceof Tree tree) {
                    Sprite objectSprite = tree.getSprite();
                    objectSprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.setPosition((x - 0.25f) * TILE_SIZE, y * TILE_SIZE);
                    objectSprite.draw(batch);
                }
            }
        }
    }

    public boolean touchedRight(float worldX, float worldY) {
        int x = (int) worldX / TILE_SIZE;
        int y = (int) worldY / TILE_SIZE;
        if (game.getGameMap().getGameObject(x, y) instanceof Artisan artisan) {
            Skin skin = GameAssetManager.getInstance().getSkin();
            Window artisanWindow = new Window(artisan.getName(), skin);
            artisanWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
            artisanWindow.setMovable(true);
            Table table = new Table();
            table.setFillParent(true);
            Table inventoryTable = new Table();
            Table artisanTable = new Table();
            refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
            table.add(artisanWindow).width(1000);
            hudStage.addActor(table);
            pauseGame = true;
            return true;
        }
        return false;

    }

    private void refreshArtisan(Window artisanWindow, Table inventoryTable, Table artisanTable, Artisan artisan) {
        inventoryTable.clear();
        artisanTable.clear();
        artisanWindow.clear();
        Skin skin = GameAssetManager.getInstance().getSkin();
        inventoryTable.add(new Label("Inventory", skin)).pad(10).row();
        artisanTable.add(new Label("Make!", skin)).pad(10).row();
        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);
            Table itemRow = new Table();
            Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
            itemRow.add(icon).size(40).padRight(10);

            itemRow.add(new Label(item.getName(), skin)).expandX().left().pad(10);
            itemRow.add(new Label("x" + quantity, skin)).expandX().right().pad(10);
            TextButton addToSellButton = new TextButton("+", skin);
            addToSellButton.setSize(20, 20);
            addToSellButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (artisan.getName().equals("fish smoker")) {
                        if (!item.getName().equals("coal") && !ObjectsRegistry.fishList.contains(item.getName())) {
                            GameView.showNotif("You can't use this item in this artisan");
                            return;
                        }
                    } else if (artisan.getName().equals("furnace")) {
                        if (!item.getName().equals("coal") && !ObjectsRegistry.oresList.contains(item.getName())) {
                            GameView.showNotif("You can't use this item in this artisan");
                            return;
                        }
                    } else {
                        if (!artisan.getPlaceableItems().contains(item)) {
                            GameView.showNotif("You can't use this item in this artisan");
                            return;
                        }
                    }
                    player.getInventory().removeFromInventory(item.getName(), 1);
                    artisan.addGameObject(item, 1);
                    refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
                }
            });
            itemRow.add(addToSellButton).width(20).height(20);
            inventoryTable.add(itemRow).fillX().row();
        }
        HashMap<GameObject, Integer> currentArtisanItems = artisan.getCurrentGameObjects();
        for (GameObject item : currentArtisanItems.keySet()) {
            int quantity = currentArtisanItems.get(item);
            Table itemRow = new Table();
            Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
            itemRow.add(icon).size(40).padRight(10);
            itemRow.add(new Label(item.getName(), skin)).expandX().left().pad(10);
            itemRow.add(new Label("x" + quantity, skin)).expandX().right().pad(10);
            TextButton backToInventoryButton = new TextButton("-", skin);
            backToInventoryButton.setSize(30, 30);
            backToInventoryButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getInventory().addToInventory(item.getName(), 1);
                    artisan.addGameObject(item, -1);
                    refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
                }
            });
            itemRow.add(backToInventoryButton).width(30).height(30);
            artisanTable.add(itemRow).fillX().row();
        }
        artisanWindow.add(
            new SplitPane(new ScrollPane(inventoryTable, skin), new ScrollPane(artisanTable, skin), false, skin)).width(
            900).height(600).pad(10).colspan(4).row();
        TextButton useButton = new TextButton("Use", skin);
        useButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (artisan.isWorking()) {
                    GameView.showNotif("Artisan is already working!");
                    return;
                }
                if (artisan.isGettable()) {
                    GameView.showNotif("First get the current object out");
                    return;
                }
                if (useArtisan(artisan)) artisan.setWorking(true);
                refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
            }
        });
        if (artisan.isWorking() && artisan.getCurrentItem() != null) {
            Label hoursLabel = new Label(artisan.getCurrentItem().processingTime-artisan.getCurrentItem().remainingTime+"/"+artisan.getCurrentItem().processingTime, skin);
            ProgressBar progressBar = new ProgressBar(0, artisan.getCurrentItem().processingTime, 1f, false, skin);
            progressBar.setColor(Color.GREEN);
            progressBar.setValue(artisan.getCurrentItem().processingTime-artisan.getCurrentItem().remainingTime);
            artisanWindow.add(hoursLabel).width(30).pad(5);
            artisanWindow.add(progressBar).width(200);
            TextButton stopButton = new TextButton("Stop", skin);
            stopButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    artisan.setWorking(false);
                    artisan.setGettable(false);
                    artisan.setOutputObject(null);
                    refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
                }
            });
            artisanWindow.add(stopButton);
            TextButton cheatButton = new TextButton("Cheat", skin);
            cheatButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    artisan.setGettable(true);
                    artisan.setWorking(false);
                    artisan.getCurrentItem().remainingTime = 0;
                    game.removeFromUpdateByTimeObjects(artisan);
                    refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
                }
            });
            artisanWindow.add(cheatButton).row();
        }
        artisanWindow.add(useButton).colspan(2).pad(10);
        TextButton closeButton = new TextButton("Close", skin);

        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                artisanWindow.remove();
                pauseGame = false;
            }
        });
        artisanWindow.add(closeButton).pad(10);
        if (artisan.isGettable()) {
            TextButton getButton = new TextButton("Get", skin);
            getButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getInventory().addToInventory(artisan.getOutputObject(), 1);
                    showNotif("You got " + artisan.getOutputObject().getName());
                    GameClient.send("updateInventory", List.of(artisan.getOutputObject().getName(), 1));
                    artisan.setGettable(false);
                    artisan.getCurrentItem().remainingTime = artisan.getCurrentItem().processingTime;
                    artisan.setOutputObject(null);
                    refreshArtisan(artisanWindow, inventoryTable, artisanTable, artisan);
                }
            });
            artisanWindow.add(getButton).pad(10).row();
        }
    }

    private boolean useArtisan(Artisan artisan) {
        String artisanName = artisan.getName();
        List<String> itemNames = artisan.getCurrentObjectNames();
        if (artisanName.equalsIgnoreCase("fish smoker")) {
            if (!itemNames.contains("coal")) {
                GameView.showNotif("you need coal for fish smoker");
                return false;
            }
            for (String s : ObjectsRegistry.fishList) {
                if (itemNames.contains(s)) {
                    artisan.addGameObject(ObjectsRegistry.create("coal"),-1);
                    artisan.addGameObject(ObjectsRegistry.create(s),-1);
                    GameObject obj = ObjectsRegistry.create("smoked fish");
                    obj.setSellPrice(ObjectsRegistry.create(s).getSellPrice() * 2);
                    game.addToUpdateByTimeObjects(artisan);
                    artisan.setOutputObject(obj);
                    return true;
                }
            }
            GameView.showNotif("you need fish in fish smoker!");
        } else if (artisanName.equalsIgnoreCase("furnace")) {
            if (!itemNames.contains("coal")) {
                GameView.showNotif("you need coal for furnace");
                return false;
            }
            for (String s : ObjectsRegistry.oresList) {
                if (itemNames.contains(s) && artisan.getCurrentObjectQuantity(s) >= 5) {
                    artisan.addGameObject(ObjectsRegistry.create("coal"),-1);
                    artisan.addGameObject(ObjectsRegistry.create(s),-5);
                    GameObject obj = ObjectsRegistry.create(s.split(" ")[0] + " bar");
                    obj.setSellPrice(ObjectsRegistry.create(s).getSellPrice() * 10);
                    game.addToUpdateByTimeObjects(artisan);
                    artisan.setOutputObject(obj);
                    GameView.showNotif("you are getting " + obj.getName());
                    return true;
                }
            }
            GameView.showNotif("you need at least 5 of an ore for furnace!");
            return false;
        } else {
            for (Artisan.artisanItem item : artisan.getItems()) {
                boolean flag = true;
                for (String s : item.ingredients.keySet()) {
                    if (!itemNames.contains(s) || !artisan.isEnough(s)) flag = false;
                }
                if (flag) {
                    for (String s : item.ingredients.keySet()) {
                        artisan.addGameObject(ObjectsRegistry.create(s),-item.ingredients.get(s));
                    }
                    artisan.setOutputObject(ObjectsRegistry.create(item.outputGameObjectName));
                    game.addToUpdateByTimeObjects(artisan);
                    GameView.showNotif("you are getting " + item.outputGameObjectName);
                    return true;
                }
            }
            GameView.showNotif("You can't make anything");
            return false;
        }
        return false;
    }

    static class Harvest {
        int x, y;
        Sprite sprite = new Sprite();
        float time = 0;

        public Harvest(int x, int y) {
            this.x = x;
            this.y = y;
            sprite.setPosition(x * TILE_SIZE, y * TILE_SIZE);
            sprite.setSize(TILE_SIZE, TILE_SIZE);
            sprite.setTexture(GameAssetManager.getInstance().getHarvestAnimation().getKeyFrame(0).getTexture());
        }

        public Sprite getSprite() {
            sprite.setRegion(GameAssetManager.getInstance().getHarvestAnimation().getKeyFrame(time, false));
            return sprite;
        }

        public boolean update(float delta) {
            time += delta;
            return time >= 2.1;
        }

    }
}
