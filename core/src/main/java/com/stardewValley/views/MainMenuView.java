package com.stardewValley.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.controllers.RegisterLoginMenuController;
import com.stardewValley.models.Result;


public class MainMenuView implements Screen {
    private Stage stage;
    private Skin skin;
    private TextButton lobbyButton;
    private TextButton profileMenuButton;
    private TextButton logoutButton;


    public MainMenuView() {
        skin = GameAssetManager.getInstance().getSkin();
        lobbyButton = new TextButton("Lobby", skin);
        profileMenuButton = new TextButton("Profile Menu", skin);
        logoutButton = new TextButton("Logout", skin);


        lobbyButton.addListener(e -> {
            GameClient.getInstance().setScreen(new LobbyMenuView());
            return true;
        });
        profileMenuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {

            }
        });
        logoutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new RegisterMenuView());
                MainMenuView.this.dispose();
            }
        });

    }


    @Override
    public void show() {
        stage = new Stage(new FitViewport(1000, 1000));
        Gdx.input.setInputProcessor(stage);
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
        table.add(new Label("Main Menu", skin,"title")).colspan(2).center().row();

        table.add(lobbyButton).colspan(2).expandX().pad(10).row();
        table.add(profileMenuButton).colspan(2).expandX().pad(10).row();
        table.add(logoutButton).colspan(2).expandX().pad(10).row();

    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.DARK_GRAY);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        stage.dispose();
    }

}

