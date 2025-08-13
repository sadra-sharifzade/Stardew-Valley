package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;

import java.io.File;
import java.util.List;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;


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
        stage = new Stage(new ScreenViewport());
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
        Texture avatarTexture = new Texture(Gdx.files.internal(GameClient.getCurrentUser().getAvatarPath()));
        Image avatarImage = new Image(new TextureRegionDrawable(new TextureRegion(avatarTexture)));
        Label nicknameLabel = new Label(GameClient.getCurrentUser().getNickName(), skin);
        nicknameLabel.setColor(Color.BLACK);
        nicknameLabel.setFontScale(1.2f);

        Table rightSideTable = new Table();
        rightSideTable.top().pad(20);
        rightSideTable.add(avatarImage).size(128, 128).padBottom(10).row();
        rightSideTable.add(nicknameLabel).padTop(10).center();


        Table fullLayout = new Table();
        fullLayout.setFillParent(true);
        fullLayout.add(splitPane).expand().fill();
        fullLayout.add(rightSideTable).width(200).top().padRight(30).padTop(30);

        stage.addActor(fullLayout);

    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(Color.DARK_GRAY);
        batch.begin();
        batch.draw(backgroundTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        batch.end();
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

