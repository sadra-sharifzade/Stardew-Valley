package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ProfileMenuController;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.badlogic.gdx.graphics.GL20;


public class ProfileMenuView implements Screen {
    private Stage stage;
    private Skin skin;
    private User user;

    private Label messageLabel;
    private Image avatarImage;
    private int currentAvatarIndex = 0;
    private final String[] avatarPaths = {
        "assets/textures/avatars/1.png",
        "assets/textures/avatars/2.png",
        "assets/textures/avatars/3.png",
        "assets/textures/avatars/4.png"
    };

    @Override
    public void show() {
        skin = GameAssetManager.getInstance().getSkin();
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        user = GameClient.getCurrentUser();

        Table content = new Table(skin);
        content.top().pad(20).defaults().pad(8).left();

        content.add(new Label("Profile Settings", skin, "title")).colspan(2).center().padBottom(20).row();

        avatarImage = new Image(new Texture(Gdx.files.internal(user.getAvatarPath())));
        Button nextAvatarBtn = new TextButton("Next Avatar", skin);
        nextAvatarBtn.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                currentAvatarIndex = (currentAvatarIndex + 1) % avatarPaths.length;
                avatarImage.setDrawable(new TextureRegionDrawable(new Texture(Gdx.files.internal(avatarPaths[currentAvatarIndex]))));
            }
        });
        content.add(avatarImage).size(80).colspan(2).center().row();
        content.add(nextAvatarBtn).colspan(2).center().row();

        TextField usernameField = new TextField(user.getUsername(), skin);
        TextField nicknameField = new TextField(user.getNickName(), skin);
        TextField emailField = new TextField(user.getEmail(), skin);

        TextField newPassField = new TextField("", skin);
        newPassField.setMessageText("New Password");

        addInput(content, "Username", usernameField);
        addInput(content, "Nickname", nicknameField);
        addInput(content, "Email", emailField);
        addInput(content, "New Password", newPassField);

        content.add(new Label("Gender: " + (user.isMale() ? "Male" : "Female"), skin)).colspan(2).left().row();
        content.add(new Label("Games Played: " + user.getGamesPlayed(), skin)).colspan(2).left().row();
        content.add(new Label("Max Money: $" + user.getMaxMoney(), skin)).colspan(2).left().row();

        messageLabel = new Label("", skin);
        content.add(messageLabel).colspan(2).center().padTop(10).row();

        TextButton saveBtn = new TextButton("Save Changes", skin);
        saveBtn.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                Result r1 = ProfileMenuController.changeUsername(usernameField.getText().trim());
                Result r2 = ProfileMenuController.changeNickname(nicknameField.getText().trim());
                Result r3 = ProfileMenuController.changeEmail(emailField.getText().trim());
                Result r4 = ProfileMenuController.changePassword(newPassField.getText().trim());

                if (!r1.isSuccess()) { showError(r1.getMessage()); return; }
                if (!r2.isSuccess()) { showError(r2.getMessage()); return; }
                if (!r3.isSuccess()) { showError(r3.getMessage()); return; }
                if (!r4.isSuccess()) { showError(r4.getMessage()); return; }

                user.setAvatarPath(avatarPaths[currentAvatarIndex]);

                //todo call this to update the user
//                GameClient.send("updateUser",user);

                showSuccess("Profile updated successfully.");
            }
        });

        TextButton backBtn = new TextButton("Back", skin);
        backBtn.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new MainMenuView());
                dispose();
            }
        });

        Table btnTable = new Table();
        btnTable.add(saveBtn).padRight(10);
        btnTable.add(backBtn);
        content.add(btnTable).colspan(2).center().padTop(20).row();

        ScrollPane scrollPane = new ScrollPane(content, skin);
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);

        Table root = new Table();
        root.setFillParent(true);
        root.add(scrollPane).expand().fill();

        stage.addActor(root);
    }

    private void addInput(Table table, String label, TextField field) {
        table.add(new Label(label + ":", skin)).right();
        table.add(field).width(250).row();
    }

    private void showError(String msg) {
        messageLabel.setColor(1, 0, 0, 1);
        messageLabel.setText(msg);
    }

    private void showSuccess(String msg) {
        messageLabel.setColor(0, 1, 0, 1);
        messageLabel.setText(msg);
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }


    @Override public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        stage.dispose();
    }
}
