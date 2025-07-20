package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.LobbyMenuView;
import com.stardewValley.client.views.LobbyView;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;

import java.awt.*;
import java.util.List;

import static com.stardewValley.client.views.GameView.*;

public class BuildingController {
    public Game game;
    public Player player;
    public BuildingController(Game game, Player player) {
        this.game = game;
        this.player = player;
        startBuildings();
    }

    private void startBuildings() {

    }


    public void update(float delta) {

    }

    public void touched(float x, float y) {
        for (Building building:game.getGameMap().getBuildings()){
            if (building.getSprite().getBoundingRectangle().contains(x, y)) {
                Skin skin = GameAssetManager.getInstance().getSkin();
                Window shopWindow = new Window(building.getName(), skin);
                shopWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
                shopWindow.setMovable(true);
                TextButton closeButton = new TextButton("Close", skin);
                closeButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        shopWindow.remove();
                        pauseGame = false;
                    }
                });
                shopWindow.add(closeButton).pad(10).row();
                stage.addActor(shopWindow);
                Gdx.input.setInputProcessor(stage);
                pauseGame = true;
            }
        }
    }

    public void draw() {
        for (Building building:game.getGameMap().getBuildings()){
            building.getSprite().draw(batch);
        }
        for (Farm farm:game.getGameMap().getFarms()){
            for (Building building:farm.getBuildings()){
                building.getSprite().draw(batch);
            }
            farm.getGreenhouse().getSprite().draw(batch);
            farm.getHome().getSprite().draw(batch);
        }
    }
}
