package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.buildings.Greenhouse;

import static com.stardewValley.client.views.GameView.*;

public class BuildingController {
    public Game game;
    public Player player;
    public BuildingController(Game game, Player player) {
        this.game = game;
        this.player = player;
    }




    public void update(float delta) {

    }

    public boolean touched(float x, float y) {
        for (Building building:game.getGameMap().getBuildings()){
            if (building.getSprite().getBoundingRectangle().contains(x, y)) {
                //TODO Amir Shop Windows
                Skin skin = GameAssetManager.getInstance().getSkin();
                Window shopWindow = new Window(building.getName(), skin);
                shopWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
                shopWindow.setMovable(true);
                TextButton closeButton = new TextButton("Close", skin);
                Table table = new Table();
                table.setFillParent(true);
                table.add(shopWindow).width(Gdx.graphics.getWidth()/3f).height(Gdx.graphics.getHeight()/3f);
                closeButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        shopWindow.remove();
                        pauseGame = false;
                        table.remove();
                    }
                });
                shopWindow.add(closeButton).pad(10).row();

                hudStage.addActor(table);
                pauseGame = true;
                return true;
            }
        }
        if (player.getFarm().getGreenhouse().getSprite().getBoundingRectangle().contains(x, y)) {
            Skin skin = GameAssetManager.getInstance().getSkin();
            Window shopWindow = new Window("Building Greenhouse", skin);
            shopWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
            shopWindow.setMovable(true);
            TextButton closeButton = new TextButton("Close", skin);
            TextButton buildButton = new TextButton("Build", skin);
            Table table = new Table();
            table.setFillParent(true);
            table.add(shopWindow);
            buildButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (player.getFarm().getGreenhouse().isFixed()) {
                        GameView.showNotif("You Have Built Greenhouse!");
                        return;
                    }
                    if (player.getMoney() < 1000) {
                        GameView.showNotif("You don't have enough money!");
                        return;
                    }
                    if (!player.getInventory().hasItem("wood", 500)) {
                        GameView.showNotif("You don't have enough wood!");
                        return;
                    }
                    player.setMoney(player.getMoney() - 1000);
                    player.getInventory().removeFromInventory("wood", 500);
                    Greenhouse greenhouse = player.getFarm().getGreenhouse();
                    greenhouse.build();
                    GameMap map = game.getGameMap();
                    for (int i = 0; i < greenhouse.getHeight(); i++) {
                        for (int j = 1; j < greenhouse.getWidth() - 1; j++) {
                            if (i < greenhouse.getHeight() - 3)
                                map.setGround(greenhouse.getX() + j, greenhouse.getY() + i, Ground.PLOWED_SOIL);
                        }
                    }
                }
            });
            closeButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    shopWindow.remove();
                    pauseGame = false;
                    table.remove();
                }
            });
            shopWindow.add(new Label("You need 1000 money   Current money: "+ player.getMoney(), skin)).pad(10).row();
            shopWindow.add(new Label("You need 500 woods    Current amount: "+ player.getInventory().getQuantity("wood"), skin)).pad(10).row();
            shopWindow.add(closeButton).pad(10);
            shopWindow.add(buildButton).pad(10);
            hudStage.addActor(table);
            pauseGame = true;
            return true;
        }
        return false;
    }

    public void draw() {
        for (Building building:game.getGameMap().getBuildings()){
            building.getSprite().draw(batch);
        }
        for (Farm farm:game.getGameMap().getFarms()){
            for (Building building:farm.getBuildings()){
                building.getSprite().draw(batch);
            }
            farm.getHome().getSprite().draw(batch);
        }
    }

    public void drawGreenhouses() {
        for (Farm farm:game.getGameMap().getFarms()){
            farm.getGreenhouse().getSprite().draw(batch);
        }
    }
}
