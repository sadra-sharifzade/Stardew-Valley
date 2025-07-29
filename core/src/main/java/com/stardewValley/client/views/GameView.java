package com.stardewValley.client.views;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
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
import com.stardewValley.models.Game;
import com.stardewValley.models.GameMap;
import com.stardewValley.models.Player;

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
    private OrthographicCamera camera;
    private ScreenViewport viewport;
    private ScreenViewport hudViewport;
    public ClientGameController controller;
    private MenuWindow menuWindow;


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
        controller = new ClientGameController(game, player);
        GameClient.setController(controller);
    }

    public static void init(Game game) {
        instance = new GameView(game);
    }

    @Override
    public void show() {
        viewport = new ScreenViewport(camera = new OrthographicCamera());
        viewport.apply();


        camera.setToOrtho(false, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        //camera.zoom = 4f;
        hudViewport = new ScreenViewport();
        hudStage = new Stage(hudViewport, batch);

        //TODO Amir sample HUD
        Label label = new Label("Hello", skin);
        Table table = new Table();
        table.setFillParent(true);
        table.add(label).left();
        hudStage.addActor(table);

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
        if (!pauseGame) {
            controller.update(delta);
            if (Gdx.input.justTouched()) {
                float x, y;
                camera.unproject(new Vector3(x = Gdx.input.getX(), y = Gdx.input.getY(), 0));
                controller.touched(x + camera.position.x - Gdx.graphics.getWidth() / 2,
                    camera.position.y + Gdx.graphics.getHeight() / 2 - y);
            }
        }
        batch.end();
        hudStage.act(delta);
        hudStage.draw();

        //for thunder
        lightningEffect.update(delta);
        lightningEffect.render();
    }

    //todo call this to show thunder
    public void triggerLightning(float screenX, float screenY) {
        lightningEffect.trigger(screenX, screenY);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        hudViewport.update(width, height, true);
    }

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    @Override
    public void hide() {}

    @Override
    public void dispose() {
        hudStage.dispose();
        lightningEffect.dispose();
    }

    @Override
    public boolean keyDown(int keycode) {
        //testing thunder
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


        controller.handleKeyPress(keycode);
        return true;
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
        if (button == Input.Buttons.LEFT) {
            if (ToolGraphicsManager.getInstance().isClickOnToolUI(screenX, screenY)) {
                return false;
            }

            int dir = getDirectionFromMouse(screenX, screenY);
            ToolGraphicsManager.getInstance().useTool(dir);
            return true;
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
