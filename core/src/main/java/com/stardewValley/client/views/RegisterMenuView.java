package com.stardewValley.client.views;

import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.stardewValley.client.controllers.RegisterLoginMenuController;
import com.stardewValley.models.Result;
import com.stardewValley.models.User;
import com.stardewValley.models.commands.clientCommands.RegisterUser;
import org.checkerframework.checker.units.qual.C;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

import static com.stardewValley.client.GameAssetManager.backgroundTexture;
import static com.stardewValley.client.views.GameView.batch;

public class RegisterMenuView implements Screen {
    public static final String[] SECURITY_QUESTIONS = {
            "What was your first pet's name?",
            "What city were you born in?",
            "What is your mother's maiden name?",
            "What was the name of your first school?",
            "What was your childhood nickname?"
    };
    private Stage stage;
    private TextField usernameField;
    private TextField passwordField;
    private TextField emailField;
    private TextField passwordConfirmField;
    private TextField nicknameField;
    private TextButton randomPasswordButton;
    private SelectBox<String> genderBox;
    private SelectBox<String> securityQuestionBox;
    private Label errorLabel;
    private TextField securityQuestionField;
    private TextButton signupButton;
    private TextButton questionButton;
    private TextButton loginButton;
    private Skin skin;

    public RegisterMenuView() {

        skin = GameAssetManager.getInstance().getSkin();
        usernameField = new TextField("", skin);
        passwordField = new TextField("", skin);
        emailField = new TextField("", skin);
        passwordConfirmField = new TextField("", skin);
        nicknameField = new TextField("", skin);
        randomPasswordButton = new TextButton("Random", skin);
        genderBox = new SelectBox<>(skin);
        securityQuestionBox = new SelectBox<>(skin);
        genderBox.setItems("Male", "Female");
        securityQuestionBox.setItems(SECURITY_QUESTIONS);
        securityQuestionBox.setVisible(false);
        securityQuestionField = new TextField("", skin);
        securityQuestionField.setVisible(false);
        signupButton = new TextButton("Sign Up", skin);
        loginButton = new TextButton("Login", skin);
        questionButton = new TextButton("Confirm", skin);
        questionButton.setVisible(false);

        errorLabel = new Label("", skin);
        errorLabel.setColor(Color.RED);
        stage = new Stage(new ScreenViewport());


        signupButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Result result = RegisterLoginMenuController.checkRegister(usernameField.getText(), passwordField.getText(),
                                                                          passwordConfirmField.getText(),
                                                                          emailField.getText());
                if (result.isSuccess()) {
                    errorLabel.setColor(Color.GREEN);
                    showError("You have successfully registered! Please choose a security question and answer it.");
                    visibleSecurityQuestion();
                } else {
                    showError(result.getMessage());
                }
            }
        });
        randomPasswordButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String password = RegisterLoginMenuController.generateRandomPassword();
                passwordField.setText(password);
                passwordConfirmField.setText(password);
            }
        });
        questionButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (securityQuestionField.getText().equals("")) {
                    errorLabel.setColor(Color.RED);
                    showError("Please enter an answer for the security question.");
                } else {
                    RegisterLoginMenuController.register(usernameField.getText(), passwordField.getText(),
                                                         passwordConfirmField.getText(), nicknameField.getText(),
                                                         emailField.getText(), genderBox.getSelected(),
                                                         Map.entry(securityQuestionBox.getSelectedIndex(),
                                                              securityQuestionField.getText()));
                }
                GameClient.getInstance().setScreen(new MainMenuView());
                RegisterMenuView.this.dispose();
            }
        });
        loginButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                GameClient.getInstance().setScreen(new LoginMenuView());
                RegisterMenuView.this.dispose();
            }
        });
        if (new File("userdata/start.txt").exists()) {
            String token = null;
            try {
                token = new BufferedReader(new FileReader("userdata/start.txt")).readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            RegisterUser reg;
            if ((reg = (RegisterUser) GameClient.sendAndWaitForResponse("defaultLogin",token,"loginNow").value) != null){
                GameClient.setCurrentUser(new User(reg.id, reg.username, reg.passwordHash, reg.passwordSalt, reg.nickname, reg.email, reg.isMale, reg.securityQuestionIndex, reg.securityQuestionAnswer,reg.avatarPath,
                                                   reg.gameIds,reg.maxMoney,reg.gamesPlayed));
                Gdx.app.postRunnable(new Runnable() {
                    public void run() {
                        GameClient.getInstance().setScreen(new MainMenuView());
                        RegisterMenuView.this.dispose();
                    }
                });
            }
        }

    }

    public void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        Table table = new Table();
        table.pad(10);
        table.setPosition(600,300);
        table.setSize(600,400);
        stage.addActor(table);
        table.add(new Label("Register Menu", skin,"title")).colspan(3).center().row();
        table.add(new Label("Username", skin)).left().pad(5);
        table.add(usernameField).expandX().fillX().pad(5).row();
        table.add(new Label("Password", skin)).left().pad(5);
        table.add(passwordField).expandX().pad(5).fillX();
        table.add(randomPasswordButton).height(60).row();
        table.add(new Label("Confirm Password", skin)).left().pad(5);
        table.add(passwordConfirmField).expandX().fillX().pad(5).row();
        table.add(new Label("Email", skin)).left().pad(5);
        table.add(emailField).expandX().fillX().pad(5).row();

        table.add(new Label("Nickname", skin)).left().pad(5);
        table.add(nicknameField).expandX().fillX().pad(5).row();
        table.add(new Label("Gender", skin)).left().pad(5);
        table.add(new CheckBox("Male", skin)).expandX().fillX().row();


        table.add(signupButton).expandX();
        table.add(loginButton).expandX().row();
        table.add(errorLabel).colspan(3).row();
        table.add(securityQuestionBox).colspan(3).left().row();
        table.add(securityQuestionField).colspan(2).width(400).expandX();
        table.add(questionButton).row();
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

    public void visibleSecurityQuestion() {
        securityQuestionBox.setVisible(true);
        securityQuestionField.setVisible(true);
        questionButton.setVisible(true);
    }

    public void disableButtons() {
        signupButton.clearListeners();
        signupButton.setTouchable(Touchable.disabled);

    }
}
