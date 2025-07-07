package com.stardewValley.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.util.PasswordUtil;
import org.checkerframework.checker.units.qual.C;

import java.io.File;
import java.util.List;


public class MainMenuView implements Screen {
    private Stage stage;
    private Skin skin;
    private TextButton lobbyButton;
    private TextButton profileMenuButton;
    private TextButton logoutButton;
    private ScrollPane onlinePlayersScrollPane;
    private Table onlinePlayersTable = new Table();


    public MainMenuView() {
        skin = GameAssetManager.getInstance().getSkin();
        lobbyButton = new TextButton("Lobby", skin);
        profileMenuButton = new TextButton("Profile Menu", skin);
        logoutButton = new TextButton("Logout", skin);


        lobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new LobbyMenuView());
                MainMenuView.this.dispose();
            }
        });
        profileMenuButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new ProfileMenuView());
                MainMenuView.this.dispose();
            }
        });
        logoutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (new File("userdata/start.txt").exists()) {
                    new File("userdata/start.txt").delete();
                }
                GameClient.setCurrentUser(null);
                GameClient.send("logout", "");
                GameClient.getInstance().setScreen(new LoginMenuView());
                MainMenuView.this.dispose();
            }
        });

    }
    public void updateOnlinePlayers(List<String> playersAndCurrentLobbies){
        onlinePlayersTable.clear();
        Label playersLabel = new Label("Online Players", skin);
        playersLabel.setColor(Color.BLACK);
        Label currentPlayerLabel = new Label("\tCurrent Lobby", skin);
        currentPlayerLabel.setColor(Color.BLACK);
        onlinePlayersTable.add(playersLabel).pad(10);
        onlinePlayersTable.add(currentPlayerLabel).pad(10).row();
        for (int i = 0; i < playersAndCurrentLobbies.size(); i+=2) {
            if (playersAndCurrentLobbies.get(i).equals(GameClient.getCurrentUser().getUsername())) continue;
            Label playerLabel = new Label(playersAndCurrentLobbies.get(i), skin);
            playerLabel.setColor(Color.RED);
            onlinePlayersTable.add(playerLabel).pad(10);
            onlinePlayersTable.add(new Label("\t" + playersAndCurrentLobbies.get(i+1), skin)).row();
        }
    }

    @Override
    public void show() {
        stage = new Stage(new FitViewport(1600,900));
        Gdx.input.setInputProcessor(stage);
        onlinePlayersTable.top().left();
        onlinePlayersScrollPane = new ScrollPane(onlinePlayersTable, skin,"boxed");
        onlinePlayersScrollPane.setFadeScrollBars(false);
        onlinePlayersScrollPane.setScrollingDisabled(true, false);
        onlinePlayersScrollPane.setScrollBarPositions(false, true);
        Container<ScrollPane> container = new Container<>(onlinePlayersScrollPane);
        container.setSize(600,750);
        Table menuTable = new Table();
        menuTable.add(new Label("Main Menu", skin)).colspan(2).center().row();
        menuTable.add(lobbyButton).colspan(2).expandX().pad(10).row();
        menuTable.add(profileMenuButton).colspan(2).expandX().pad(10).row();
        menuTable.add(logoutButton).colspan(2).expandX().pad(10).row();
        menuTable.setSize(500,600);
        SplitPane splitPane = new SplitPane(menuTable,container,false,skin);
        splitPane.setFillParent(true);
        splitPane.setSplitAmount(0.6f);
        stage.addActor(splitPane);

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

