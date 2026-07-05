package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.RegisterLoginMenuController;
import com.stardewValley.models.Result;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;


public class LoginMenuView implements Screen {
    private Stage stage;
    private Skin skin;
    private TextField usernameField;
    private TextField passwordField;
    private Label errorLabel;
    private TextButton loginButton;
    private TextButton forgetPasswordButton;
    private TextButton backToSignupButton;
    private Label questionLabel;
    private TextField securityQuestionField;
    private TextButton confirmButton;
    private CheckBox stayLoggedInCheckBox;

    public LoginMenuView() {
        skin = GameAssetManager.getInstance().getSkin();
        usernameField = new TextField("", skin);
        passwordField = new TextField("", skin);
        loginButton = new TextButton("Login", skin);
        forgetPasswordButton = new TextButton("Forget Password", skin);
        backToSignupButton = new TextButton("Back to Register", skin);
        confirmButton = new TextButton("Confirm", skin);
        confirmButton.setVisible(false);
        errorLabel = new Label("", skin);
        errorLabel.setColor(Color.RED);
        questionLabel = new Label("", skin);
        questionLabel.setVisible(false);
        securityQuestionField = new TextField("", skin);
        securityQuestionField.setVisible(false);
        stayLoggedInCheckBox = new CheckBox("Stay Logged in", skin);

        loginButton.addListener(e -> {
            if (!loginButton.isPressed()) return false;
            Result rs = RegisterLoginMenuController.login(usernameField.getText(), passwordField.getText(),
                                                          stayLoggedInCheckBox.isChecked());
            if (rs.isSuccess()) {
                GameClient.getInstance().setScreen(new MainMenuView());
                this.dispose();
            } else {
                showError(rs.getMessage());
            }
            return true;
        });
        forgetPasswordButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                confirmButton.setVisible(true);
                errorLabel.setColor(Color.GREEN);
                showError("Enter your username and press confirm");
            }
        });
        backToSignupButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new RegisterMenuView());
                LoginMenuView.this.dispose();
            }
        });
        confirmButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (securityQuestionField.isVisible()) {
                    if (RegisterLoginMenuController.forgetPassword(usernameField.getText(),
                                                                   securityQuestionField.getText())) {
                        showError("Type your new password and press confirm");
                        securityQuestionField.setVisible(false);
                        questionLabel.setVisible(false);
                        usernameField.setDisabled(true);
                        securityQuestionField.setDisabled(true);
                    } else {
                        errorLabel.setColor(Color.RED);
                        showError("Your Answer is Incorrect!");
                    }
                } else {
                    if (usernameField.isDisabled()) {
                        Result rs = RegisterLoginMenuController.changePassword(usernameField.getText(),
                                                                               passwordField.getText());
                        if (rs.isSuccess()) {
                            GameClient.getInstance().setScreen(new MainMenuView());
                            dispose();
                        } else {
                            showError(rs.getMessage());
                        }
                    } else {
                        if ((boolean) GameClient.sendAndWaitForResponse("checkUsernameUnique",usernameField.getText(),"isUsernameUnique").value) {
                            showError("there is no user with that username");
                            return;
                        }
                        int questionIndex = (int) GameClient.sendAndWaitForResponse("getUserSecurityQuestion",
                                                                                    usernameField.getText(),
                                                                                    "userSecurityQuestionIndex").value;
                        if (questionIndex != -1) {
                            questionLabel.setText(RegisterMenuView.SECURITY_QUESTIONS[questionIndex]);
                            securityQuestionField.setVisible(true);
                            questionLabel.setVisible(true);
                            showError("Enter your security question answer and press confirm");
                        } else {
                            errorLabel.setColor(Color.RED);
                            showError("Invalid Username!");
                        }
                    }
                }
            }
        });
    }

    public void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
        table.add(new Label("Login Menu", skin,"title")).colspan(2).center().row();
        table.add(new Label("Username", skin)).left().pad(5);
        table.add(usernameField).expandX().fillX().pad(5).row();

        table.add(new Label("Password", skin)).left().pad(5);
        table.add(passwordField).expandX().fillX().pad(5).row();
        table.add(stayLoggedInCheckBox).expandX().fillX().pad(5).row();
        table.add(loginButton).colspan(2).expandX().pad(5).row();
        table.add(forgetPasswordButton).colspan(2).expandX().pad(5).row();
        table.add(backToSignupButton).colspan(2).expandX().pad(5).row();
        table.add(errorLabel).colspan(2).pad(5).row();
        table.add(questionLabel).fillX().pad(5);
        table.add(securityQuestionField).expandX().fillX().pad(5).row();
        table.add(confirmButton).colspan(2).expandX().pad(5).row();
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

