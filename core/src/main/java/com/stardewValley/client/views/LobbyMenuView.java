package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.commands.serverCommands.LobbyWrapper;

import java.util.ArrayList;
import java.util.List;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;

public class LobbyMenuView implements Screen {
    private Stage stage;
    private Skin skin = GameAssetManager.getInstance().getSkin();
    private TextButton createNewLobbyButton;
    private TextButton chooseFromSavedGamesButton;
    private ScrollPane activeLobbiesScrollPane;
    private com.badlogic.gdx.scenes.scene2d.ui.List<String> activeLobbiesList = new com.badlogic.gdx.scenes.scene2d.ui.List<>(skin);
    private TextField searchIDTextField = new TextField("", skin);
    private TextButton searchIDButton = new TextButton("Search", skin);
    private TextButton refreshLobbiesButton = new TextButton("Refresh List", skin);
    private TextButton joinLobbyButton = new TextButton("Join Lobby", skin);
    private List<LobbyWrapper> lobbiesInfo = new ArrayList<LobbyWrapper>();


    public LobbyMenuView() {
        createNewLobbyButton = new TextButton("Create a New Lobby", skin);
        chooseFromSavedGamesButton = new TextButton("Saved Games", skin);
        createNewLobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Dialog dialog = new Dialog("Create Lobby", skin) {
                    @Override
                    protected void result(Object object) {
                    }
                };
                dialog.pad(20);

                TextField nicknameField = new TextField("", skin);
                CheckBox isPrivateCheckBox = new CheckBox("Private", skin);
                CheckBox isInvisibleCheckBox = new CheckBox("Invisible", skin);
                Label passwordLabel = new Label("Lobby Password:", skin);
                TextField passwordField = new TextField("", skin);
                passwordField.setVisible(false);
                passwordLabel.setVisible(false);

                TextButton createButton = new TextButton("Create", skin);
                createButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        LobbyWrapper lobbyWrapper= (LobbyWrapper)GameClient.sendAndWaitForResponse("createLobby",
                                        List.of(nicknameField.getText(), "" + isPrivateCheckBox.isChecked(),
                                                "" + isInvisibleCheckBox.isChecked(), passwordField.getText(),
                                                GameClient.getCurrentUser().getId() + ""),"lobbyInfo").value;
                        LobbyView screen = new LobbyView();
                        screen.updateInfo(lobbyWrapper);
                        GameClient.getInstance().setScreen(screen);
                        LobbyMenuView.this.dispose();
                    }
                });
                isPrivateCheckBox.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        if (isPrivateCheckBox.isChecked()) {
                            passwordField.setVisible(true);
                            passwordLabel.setVisible(true);
                        } else {
                            passwordField.setVisible(false);
                            passwordLabel.setVisible(false);
                        }
                    }
                });

                dialog.getContentTable().add(new Label("Lobby Nickname:", skin)).left();
                dialog.getContentTable().add(nicknameField).width(500).row();
                dialog.getContentTable().add(isInvisibleCheckBox).row();
                dialog.getContentTable().add(isPrivateCheckBox).row();
                dialog.getContentTable().add(passwordLabel).left();
                dialog.getContentTable().add(passwordField).width(500).row();
                dialog.getButtonTable().add(createButton).padTop(10);
                dialog.button("Cancel", false);
                dialog.show(stage);
            }
        });
        chooseFromSavedGamesButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Dialog dialog = new Dialog("Create Lobby", skin) {
                    @Override
                    protected void result(Object object) {
                    }
                };
                dialog.pad(20);
                com.badlogic.gdx.scenes.scene2d.ui.List<Integer> gamesList = new com.badlogic.gdx.scenes.scene2d.ui.List<>(skin);
                String gameIds = (String)GameClient.sendAndWaitForResponse("getSavedGames","","savedGames").value;
                System.out.println(gameIds);
                GameClient.getCurrentUser().setGameIds(gameIds);
                System.out.println(GameClient.getCurrentUser().getGameIds());
                gamesList.setItems(GameClient.getCurrentUser().getGameIds().toArray(new Integer[0]));
                TextButton startButton = new TextButton("Start", skin);
                startButton.addListener(new ClickListener() {
                    @Override
                    public void clicked(InputEvent event, float x, float y) {
                        GameClient.send("startSavedGame",gamesList.getSelected());
                        Gdx.app.postRunnable(new Runnable() {
                            public void run() {
                                Screen screen = GameClient.getInstance().getScreen();
                                GameClient.getInstance().setScreen(new MessageMenuView("Wait for other players to join..."));
                                screen.dispose();
                            }
                        });
                    }
                });
                dialog.getContentTable().add(new ScrollPane(gamesList)).height(400).row();
                dialog.getButtonTable().add(startButton).width(500);
                dialog.button("Cancel", false);
                dialog.show(stage);
            }
        });
        searchIDButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                activeLobbiesList.clear();
                String id = searchIDTextField.getText();
                for (LobbyWrapper lobby : lobbiesInfo) {
                    if (lobby.getId().equals(id)) {
                        activeLobbiesList.setItems(lobby.getNickName()+"\t\t"+lobby.getAdminNickname()+"\t\t"+lobby.getPlayerNicknames());
                    }
                }
            }
        });


    }
    public void refreshLobbies() {
        lobbiesInfo = (List<LobbyWrapper>)(GameClient.sendAndWaitForResponse("getAllLobbies", "", "allLobbiesInfo")).value;
        Array<String> visibleList = new Array<>();
        for (LobbyWrapper lobby : lobbiesInfo) {
            if (!lobby.isInvisible()) {
                visibleList.add(lobby.getNickName()+"\t\t"+lobby.getAdminNickname()+"\t\t"+lobby.getPlayerNicknames());
            }
        }
        activeLobbiesList.setItems(visibleList);
    }
    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        refreshLobbies();
        activeLobbiesScrollPane = new ScrollPane(activeLobbiesList, skin, "boxed");
        activeLobbiesScrollPane.setFadeScrollBars(false);
        activeLobbiesScrollPane.setScrollingDisabled(true, false);
        activeLobbiesScrollPane.setScrollBarPositions(false, true);
        Table container = new Table();
        refreshLobbiesButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                refreshLobbies();
            }
        });
        joinLobbyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String nickname = activeLobbiesList.getSelected().split("\t\t")[0];
                for (LobbyWrapper lobby : lobbiesInfo) {
                    if (lobby.getNickName().equals(nickname)) {
                        if (lobby.isPrivate()){
                            Dialog dialog = new Dialog("Join Private Lobby", skin) {
                                @Override
                                protected void result(Object object) {
                                }
                            };
                            dialog.pad(20);
                            Label infoLabel = new Label("Lobby Password:", skin);
                            TextField passwordField = new TextField("", skin);
                            Label errorLabel = new Label("Password Incorrect!", skin);
                            errorLabel.setVisible(false);
                            errorLabel.setColor(Color.RED);
                            TextButton joinButton = new TextButton("Join", skin);
                            joinButton.addListener(new ClickListener() {
                                @Override
                                public void clicked(InputEvent event, float x, float y) {
                                    if (lobby.getPassword().equals(passwordField.getText())) {
                                        LobbyWrapper lobby2 = (LobbyWrapper)GameClient.sendAndWaitForResponse("joinLobby",lobby.getId(),"joinedLobbyInfo").value;
                                        LobbyView view = new LobbyView();
                                        view.updateInfo(lobby2);
                                        GameClient.getInstance().setScreen(view);
                                        LobbyMenuView.this.dispose();
                                    } else{
                                        errorLabel.setVisible(true);
                                    }
                                }
                            });
                            dialog.getContentTable().add(infoLabel).left().row();
                            dialog.getContentTable().add(passwordField).expandX().fillX().row();
                            dialog.getContentTable().add(errorLabel).left().row();
                            dialog.getButtonTable().add(joinButton).padTop(10);
                            dialog.button("Cancel", false);
                            dialog.show(stage);
                        } else{
                            LobbyWrapper lobby2 = (LobbyWrapper)GameClient.sendAndWaitForResponse("joinLobby",lobby.getId(),"joinedLobbyInfo").value;
                            LobbyView view = new LobbyView();
                            view.updateInfo(lobby2);
                            GameClient.getInstance().setScreen(view);
                            LobbyMenuView.this.dispose();
                        }
                    }
                }
            }
        });
        container.pad(20);
        container.defaults().pad(10);
        container.add(new Label("Search Lobby ID: ", skin));
        container.add(searchIDTextField).expandX().fillX();
        container.add(searchIDButton).row();
        container.add(activeLobbiesScrollPane).width(600).height(500).colspan(3).row();
        container.add(joinLobbyButton);
        container.add(refreshLobbiesButton);
        Table menuTable = new Table();
        menuTable.add(new Label("Lobby Menu", skin,"title")).colspan(2).center().row();
        menuTable.add(createNewLobbyButton).colspan(2).expandX().pad(10).row();
        menuTable.add(chooseFromSavedGamesButton).colspan(2).expandX().pad(10).row();
        SplitPane splitPane = new SplitPane(container, menuTable, false, skin);
        splitPane.setFillParent(true);
        splitPane.setSplitAmount(0.4f);
        stage.addActor(splitPane);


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
