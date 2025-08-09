package com.stardewValley.client.views;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.client.controllers.FriendshipUI;
import com.stardewValley.client.controllers.GiftUI;
import com.stardewValley.client.controllers.ToolGraphicsManager;
import com.stardewValley.models.*;
import com.stardewValley.models.Game;
import com.stardewValley.models.GameMap;
import com.stardewValley.models.Player;
import com.stardewValley.models.enums.FishMovementType;
import com.stardewValley.models.enums.Season;
import com.stardewValley.models.enums.Weather;

import static com.stardewValley.client.controllers.MapController.TILE_SIZE;

public class GameView implements Screen, InputProcessor {
    public static SpriteBatch batch = new SpriteBatch();
    public static Stage hudStage;
    public static boolean pauseGame = false;
    private static GameView instance;
    private Skin skin = GameAssetManager.getInstance().getSkin();
    private Game game;
    private Player player;
    private GameMap gameMap;
    public OrthographicCamera camera;
    private ScreenViewport viewport;
    private ScreenViewport hudViewport;
    public ClientGameController controller;
    private MenuWindow menuWindow;
    private CraftingWindow craftingWindow;
    private CookingWindow cookingWindow;
    private Label clockLabel;
    private Label clockLabel2;
    private Texture clockTexture;
    private Image clockImage;
    private Texture weatherTexture;
    private Image weatherImage;
    private Texture seasonTexture;
    private Image seasonImage;
    private ChatWindow chatWindow;
    private TextButton chatToggleButton;
    private TextField energyInput;
    private Window energyWindow;
    private boolean energyWindowVisible = false;

    private void createEnergyInputWindow() {
        // ایجاد پنجره
        energyWindow = new Window("CHEAT CODE", skin);
        energyWindow.setModal(false);
        energyWindow.setMovable(false);
        energyWindow.setSize(300, 300);

        // ایجاد استایل برای TextField با فونت موجود
        TextField.TextFieldStyle textFieldStyle = skin.get(TextField.TextFieldStyle.class);
        if (textFieldStyle == null || textFieldStyle.font == null) {
            // اگر استایل وجود نداشت، یک استایل ساده ایجاد می‌کنیم
            textFieldStyle = new TextField.TextFieldStyle();
            textFieldStyle.font = new BitmapFont(); // فونت پیش‌فرض
            textFieldStyle.fontColor = Color.WHITE;
            textFieldStyle.background = skin.getDrawable("default-rect");
        }

        energyInput = new TextField("", textFieldStyle);
        energyInput.setMessageText("0-200");
        energyInput.setTextFieldFilter(new TextField.TextFieldFilter.DigitsOnlyFilter());

        // ایجاد دکمه تایید
        TextButton applyButton = new TextButton("CONFIRM", skin);
        applyButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                String input = energyInput.getText();
                if (!input.isEmpty()) {
                    try {
                        int newEnergy = Integer.parseInt(input);
                        if (newEnergy >= 0 && newEnergy <= 200) {
                            player.setEnergy(newEnergy);
                            energyWindow.setVisible(false);
                            energyWindowVisible = false;
                        } else {
                            energyInput.setMessageText("0-200");
                        }
                    } catch (NumberFormatException e) {
                        energyInput.setMessageText("Number!");
                    }
                }
            }
        });

        // چیدمان المان‌ها
        Table contentTable = new Table();
        contentTable.pad(10);
        contentTable.add(new Label("", skin)).padBottom(10).row();
        contentTable.add(energyInput).width(250).padBottom(10).row();
        contentTable.add(applyButton);

        energyWindow.add(contentTable);
        energyWindow.setVisible(false);
        hudStage.addActor(energyWindow);

        // وسط چین کردن پنجره
        centerWindow(energyWindow);
    }

    private void centerWindow(Window window) {
        if (window.getStage() != null) {
            window.setPosition(
                (hudStage.getWidth() - window.getWidth()) / 2,
                (hudStage.getHeight() - window.getHeight()) / 2
            );
        }
    }

    private Color dayNightOverlayColor = new Color(0, 0, 0, 0);
    private Texture whitePixelTexture;

    private ProgressBar energyBar;
    private Label energyLabel;
    private Table energyTable;

    private void createEnergyUI() {
        // ایجاد ProgressBar با استفاده از skin موجود
        energyBar = new ProgressBar(0, 200, 1, false, skin);
        energyBar.setValue(player.getEnergy());

        // ایجاد لیبل انرژی
        energyLabel = new Label("انرژی: " + player.getEnergy() + "/200", skin);

        // ایجاد جدول برای چیدمان
        energyTable = new Table();
        energyTable.setFillParent(true);
        energyTable.bottom().right().pad(20);

        // اضافه کردن المان‌ها به جدول
        energyTable.add(energyLabel).padRight(10);
        energyTable.add(energyBar).width(200).height(20);

        // اضافه کردن به Stage
        hudStage.addActor(energyTable);
    }


    //for thunder
    private final LightningEffect lightningEffect = new LightningEffect();
    public static GameView getInstance() {
        return instance;
    }
    public static Game getGame() {
        return instance.game;
    }
    public static Player getPlayer() {
        return instance.player;
    }
    private GameView(Game game) {
        this.game = game;
        gameMap = game.getGameMap();
        player = game.getPlayerByConnectionId(GameClient.getInstance().getClient().getID());
        viewport = new ScreenViewport(camera = new OrthographicCamera());
        viewport.apply();


        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        //camera.zoom = 4f;
        hudViewport = new ScreenViewport();
        hudStage = new Stage(hudViewport, batch);
        instance = this;
        controller = new ClientGameController(game, player);
        GameClient.setController(controller);
    }

    public static void init(Game game) {
        instance = new GameView(game);
    }

    public static void refreshChat() {
        if (instance.chatWindow != null) {
            instance.chatWindow.refreshChat();
        }
    }

    public static void showNotif(String s) {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window window = new Window("Mention", skin);
        window.pad(20);
        window.add(new Label(s,skin)).pad(20);
        window.row();
        TextButton ok = new TextButton("OK", skin);
        ok.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                window.remove();
            }
        });
        window.add(ok).pad(20);
        window.pack();
        Table container = new Table();
        container.setFillParent(true);
        container.add(window);
        hudStage.addActor(container);
    }

    @Override
    public void show() {



        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixelTexture = new Texture(pixmap);
        pixmap.dispose();


        //TODO HUD
        clockTexture = new Texture(Gdx.files.internal("textures/clock/clock.png"));
        clockImage = new Image(clockTexture);
        if(ClientGameController.game.getCurrentWeather() == Weather.SNOWY) {
            weatherTexture = new Texture(Gdx.files.internal("textures/clock/snowy.png"));
            weatherImage = new Image(weatherTexture);
        } else if(ClientGameController.game.getCurrentWeather() == Weather.RAINY) {
            weatherTexture = new Texture(Gdx.files.internal("textures/clock/rainy.png"));
            weatherImage = new Image(weatherTexture);
        } else if(ClientGameController.game.getCurrentWeather() == Weather.SUNNY) {
            weatherTexture = new Texture(Gdx.files.internal("textures/clock/sunny.png"));
            weatherImage = new Image(weatherTexture);
        } else {
            weatherTexture = new Texture(Gdx.files.internal("textures/clock/stormy.png"));
            weatherImage = new Image(weatherTexture);
        }
        if(ClientGameController.game.getDateAndTime().getCurrentSeason() == Season.SPRING) {
            seasonTexture = new Texture(Gdx.files.internal("textures/clock/spring.png"));
            seasonImage = new Image(seasonTexture);
        } else if (ClientGameController.game.getDateAndTime().getCurrentSeason() == Season.SUMMER) {
            seasonTexture = new Texture(Gdx.files.internal("textures/clock/summer.png"));
            seasonImage = new Image(seasonTexture);
        } else if(ClientGameController.game.getDateAndTime().getCurrentSeason() == Season.WINTER) {
            seasonTexture = new Texture(Gdx.files.internal("textures/clock/winter.png"));
            seasonImage = new Image(seasonTexture);
        } else {
            seasonTexture = new Texture(Gdx.files.internal("textures/clock/fall.png"));
            seasonImage = new Image(seasonTexture);
        }



        Table clockTable = new Table();
        clockTable.setFillParent(true);
        clockTable.top().right().padTop(15).padRight(15);
        clockTable.add(clockImage).width(288).height(236);
        hudStage.addActor(clockTable);

        Table weatherTable = new Table();
        weatherTable.setFillParent(true);
        weatherTable.top().right().padTop(80).padRight(130);
        weatherTable.add(weatherImage).width(55).height(40);
        hudStage.addActor(weatherTable);

        Table seasonTable = new Table();
        seasonTable.setFillParent(true);
        seasonTable.top().right().padTop(80).padRight(40);
        seasonTable.add(seasonImage).width(50).height(40);
        hudStage.addActor(seasonTable);

        clockLabel = new Label("10:44 AM", skin);
        clockLabel.setColor(Color.BLACK);

        clockLabel2 = new Label("10:44 AM", skin);
        clockLabel2.setColor(Color.BLACK);

        Table overlayTable = new Table();
        overlayTable.setFillParent(true);
        overlayTable.top().right().padTop(35).padRight(50);
        overlayTable.add(clockLabel).left();
        overlayTable.row();
        overlayTable.add(clockLabel2).left().padTop(60);
        hudStage.addActor(overlayTable);
        chatToggleButton = new TextButton("Chat", skin);
        chatToggleButton.setPosition(10,120);
        chatToggleButton.addListener(new ClickListener() {
            public void clicked(InputEvent event, float x, float y) {
                if (chatWindow==null){
                    chatWindow = new ChatWindow(player);
                    hudStage.addActor(chatWindow);
                    pauseGame = true;
                } else {
                    chatWindow.remove();
                    chatWindow = null;
                    pauseGame = false;
                }

            }
        });
        hudStage.addActor(chatToggleButton);

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(hudStage);
        multiplexer.addProcessor(this);
        Gdx.input.setInputProcessor(multiplexer);

        FriendshipUI.getInstance().init(hudStage, skin);
        GiftUI.getInstance().init(hudStage,skin);

        ToolGraphicsManager.getInstance().init(hudStage, skin, player);
        menuWindow = new MenuWindow(player, skin);
        menuWindow.setVisible(false);
        hudStage.addActor(menuWindow);

        craftingWindow = new CraftingWindow(player, skin);
        craftingWindow.setVisible(false);
        hudStage.addActor(craftingWindow);
        cookingWindow = new CookingWindow(player, skin);
        cookingWindow.setVisible(false);
        hudStage.addActor(cookingWindow);
        Texture friendIconTexture = new Texture(Gdx.files.internal("textures/friends.png"));
        ImageButton friendsButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(friendIconTexture)));

        friendsButton.getImage().setScaling(Scaling.fit);
        friendsButton.setSize(100, 100);

        friendsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                FriendshipUI.getInstance().toggle();
            }
        });

        Table buttonTable = new Table();
        buttonTable.setFillParent(true);
        buttonTable.bottom().left().pad(10);
        buttonTable.add(friendsButton).size(100);

        hudStage.addActor(buttonTable);


        createEnergyUI();
        createEnergyInputWindow();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.position.x = player.getFloatX();
        camera.position.y = player.getFloatY();
        float halfWidth = camera.viewportWidth / 2f;
        float halfHeight = camera.viewportHeight / 2f;
        camera.position.x = MathUtils.clamp(camera.position.x, halfWidth, 100 * TILE_SIZE - halfWidth);
        camera.position.y = MathUtils.clamp(camera.position.y, halfHeight, 100 * TILE_SIZE - halfHeight);
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        controller.draw();
        controller.update(delta);
        batch.end();



        clockLabel.setText(controller.getFormattedGameTime());
        clockLabel2.setText(controller.getFormattedGameTime2());
        hudStage.act(delta);
        hudStage.draw();
        updateDayNightOverlay();
        if (dayNightOverlayColor.a > 0f) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            hudStage.getBatch().begin();
            hudStage.getBatch().setColor(dayNightOverlayColor);
            hudStage.getBatch().draw(whitePixelTexture, 0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
            hudStage.getBatch().setColor(Color.WHITE);
            hudStage.getBatch().end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        lightningEffect.update(delta);
        lightningEffect.render();

        energyBar.setValue(player.getEnergy());
        energyLabel.setText("انرژی: " + player.getEnergy() + "/200");

        if (energyWindowVisible) {
            centerWindow(energyWindow);
        }
    }

    public void triggerLightning(float screenX, float screenY) {
        lightningEffect.trigger(screenX, screenY);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        hudViewport.update(width, height, true);
        chatToggleButton.setPosition(10,120);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        clockTexture.dispose();
        hudStage.dispose();
        lightningEffect.dispose();
        whitePixelTexture.dispose();

        if (energyTable != null) energyTable.remove();
        if (energyBar != null) energyBar.remove();
        if (energyLabel != null) energyLabel.remove();
    }

    @Override
    public boolean keyDown(int keycode) {
        //testing thunder
        if(keycode == Input.Keys.L) {
            ClientGameController.game.getDateAndTime().nextHour();
        }
        if (player.getIsPassedOut()) return false;
        if(keycode ==  Input.Keys.SPACE) {
            triggerLightning(
                MathUtils.random(Gdx.graphics.getWidth()),
                MathUtils.random(Gdx.graphics.getHeight()/2)
            );
            return true;
        }

        if (keycode == Input.Keys.ESCAPE) {
            boolean willShow = !menuWindow.isVisible();
            menuWindow.setVisible(!menuWindow.isVisible());
            menuWindow.getCurrentTab().clear();
            if (willShow) {
                menuWindow.centerWindow();
                hudStage.setKeyboardFocus(menuWindow);
                hudStage.setScrollFocus(menuWindow);

            }
            return true;
        }

        if (keycode == Input.Keys.T) {
            ToolGraphicsManager.getInstance().toggleToolMenu();
            return true;
        }



        if (keycode == Input.Keys.B) {
            boolean willShow = !craftingWindow.isVisible();
            craftingWindow.setVisible(!craftingWindow.isVisible());
            if (willShow) {
                craftingWindow.centerWindow();
                hudStage.setKeyboardFocus(craftingWindow);
                hudStage.setScrollFocus(craftingWindow);

            }
            return true;
        }

        if (keycode == Input.Keys.C) {
            boolean willShow = !cookingWindow.isVisible();
            cookingWindow.setVisible(!cookingWindow.isVisible());
            if (willShow) {
                cookingWindow.centerWindow();
                hudStage.setKeyboardFocus(cookingWindow);
                hudStage.setScrollFocus(cookingWindow);

            }
            return true;
        }

        if (keycode == Input.Keys.E) {
            if(player.getCurrentItem() == null) {
                showErrorDialog();
                return true;
            }
            if(player.getCurrentItem().isEatable()) {
                player.startEating(player.getCurrentItem());
            }
            else {
                showErrorDialog();
            }
            return true;
        }

        if (keycode == Input.Keys.P) {
            if (!energyWindowVisible) {
                energyInput.setText(""); // پاک کردن محتوای قبلی
                energyWindow.setVisible(true);
                centerWindow(energyWindow);
                energyWindowVisible = true;
                hudStage.setKeyboardFocus(energyInput);
                return true;
            }
        }


        controller.handleKeyPress(keycode);
        return true;
    }

    private void showErrorDialog() {
        Dialog dialog = new Dialog("Error", skin) {
            @Override
            protected void result(Object object) {
                // وقتی کاربر OK را زد
                this.hide();
            }
        };

        dialog.text("it's not a food");
        dialog.button("OK", true);
        dialog.show(hudStage);
        dialog.setSize(650, 200);
        dialog.setPosition(
            (hudStage.getWidth() - dialog.getWidth()) / 2,
            (hudStage.getHeight() - dialog.getHeight()) / 2
        );
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        float x, y;
        camera.unproject(new Vector3(x = screenX, y = screenY, 0));
        float worldX = x + camera.position.x - Gdx.graphics.getWidth() / 2;
        float worldY = camera.position.y + Gdx.graphics.getHeight() / 2 - y;
        if (button == Input.Buttons.LEFT) {
            if (ToolGraphicsManager.getInstance().isClickOnToolUI(screenX, screenY)) {
                return true;
            } else if (controller.touchedLeft(worldX, worldY)){
                return true;
            } else{
                int dir = getDirectionFromMouse(screenX, screenY);
                ToolGraphicsManager.getInstance().useTool(dir);
                return true;
            }

        } else if (button == Input.Buttons.RIGHT) {
            if (controller.touchedRight(worldX, worldY)) {
                return true;
            }
        }

        return false;
    }

    private int getDirectionFromMouse(int x, int y) {
        int screenWidth = Gdx.graphics.getWidth();
        int screenHeight = Gdx.graphics.getHeight();

        if (x < screenWidth/3 && y < screenHeight/3) return 7;

        if (x > screenWidth/3 && x < 2*screenWidth/3 && y < screenHeight/3) return 8;

        if (x > 2*screenWidth/3 && y < screenHeight/3) return 9;

        if (x < screenWidth/3 && y > screenHeight/3 && y < 2*screenHeight/3) return 4;

        if (x > screenWidth/3 && x < 2*screenWidth/3 &&
            y > screenHeight/3 && y < 2*screenHeight/3) return 5;

        if (x > 2*screenWidth/3 && y > screenHeight/3 && y < 2*screenHeight/3) return 6;

        if (x < screenWidth/3 && y > 2*screenHeight/3) return 1;

        if (x > screenWidth/3 && x < 2*screenWidth/3 && y > 2*screenHeight/3) return 2;

        if (x > 2*screenWidth/3 && y > 2*screenHeight/3) return 3;

        return 5;
    }

    private void updateDayNightOverlay() {
        int hour = game.getDateAndTime().getTime();

        float alpha;

        if (hour >= 6 && hour <= 15) {
            alpha = 0f;
        } else if (hour >= 16 && hour <= 18) {
            alpha = 0.2f + 0.1f * (hour - 16);
        } else if (hour >= 19 || hour <= 5) {
            alpha = 0.5f;
        } else {
            alpha = 0f;
        }

        dayNightOverlayColor.set(0, 0, 0, alpha);
    }



    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
}
