package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;

import java.util.List;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;


public class LobbyView implements Screen {
    private Stage stage;
    private Skin skin =  GameAssetManager.getInstance().getSkin();;
    private Table lobbyInfoTable = new Table();
    private TextButton startButton = new TextButton("Start Game", skin);
    private TextButton leaveLobbyButton = new TextButton("Leave Lobby", skin);
    private boolean canStartGame;
    public void updateInfo(List<String> info){
        lobbyInfoTable.clear();
        Label nicknameLabel = new Label("Nickname: " + info.get(1), skin);
        Label idLabel = new Label("\tID: " + info.get(0), skin);
        nicknameLabel.setColor(Color.BLACK);
        idLabel.setColor(Color.BLACK);
        nicknameLabel.setFontScale(2);
        idLabel.setFontScale(2);
        lobbyInfoTable.add(nicknameLabel).pad(10);
        lobbyInfoTable.add(idLabel).pad(10).row();
        lobbyInfoTable.add(new Label(info.get(2)+" (admin)", skin)).pad(10).row();
        canStartGame = !info.get(3).equals("");
        for (int i = 3; i < 6; i++){
            lobbyInfoTable.add(new Label(info.get(i), skin)).pad(10).row();
        }
        if (info.get(2).equals(GameClient.getCurrentUser().getNickName())){
            startButton.setVisible(true);
        }
    }
    public void updateInfo(LobbyWrapper wrapper){
        lobbyInfoTable.clear();
        Label nicknameLabel = new Label("Nickname: " + wrapper.getNickName(), skin);
        Label idLabel = new Label("\tID: " + wrapper.getId(), skin);
        nicknameLabel.setColor(Color.BLACK);
        idLabel.setColor(Color.BLACK);
        nicknameLabel.setFontScale(2);
        idLabel.setFontScale(2);
        lobbyInfoTable.add(nicknameLabel).pad(10);
        lobbyInfoTable.add(idLabel).pad(10).row();
        lobbyInfoTable.add(new Label(wrapper.getAdminNickname()+" (admin)", skin)).pad(10).row();
        canStartGame = !wrapper.getPlayerNicknames().equals("");
        for (String name:wrapper.getPlayerNicknames().split(",")){
            lobbyInfoTable.add(new Label(name, skin)).pad(10).row();
        }
        if (wrapper.getAdminNickname().equals(GameClient.getCurrentUser().getNickName())){
            startButton.setVisible(true);
        }
    }
    public LobbyView(){
        startButton.setVisible(false);

    }
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        lobbyInfoTable.top().left();

        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!canStartGame) return;
                GameClient.send("startGame","");
                GameClient.getInstance().setScreen(new ChooseMapView());
                LobbyView.this.dispose();
            }
        });
        leaveLobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.send("leaveLobby","");
                GameClient.getInstance().setScreen(new LobbyMenuView());
                LobbyView.this.dispose();
            }
        });
        Gdx.input.setInputProcessor(stage);
        Table container = new Table();
        container.setFillParent(true);
        container.add(new ScrollPane(lobbyInfoTable,skin,"boxed")).height(750).colspan(2).pad(10).row();
        container.add(leaveLobbyButton).pad(10);
        container.add(startButton).pad(10).row();

        stage.addActor(container);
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
