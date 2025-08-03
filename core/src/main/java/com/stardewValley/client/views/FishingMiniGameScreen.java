package com.stardewValley.client.views;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.ClientGameController;
import com.stardewValley.models.Player;
import com.stardewValley.models.enums.FishMovementType;
import com.stardewValley.models.livingThing.Fish;

import java.util.List;
import java.util.Set;

public class FishingMiniGameScreen implements Screen {
    private Stage stage;
    private Skin skin;
    private Texture fishTexture;
    private Texture greenBarTexture;
    private Texture backgroundTexture;

    private Image fishImage;
    private Image greenBar;
    private ProgressBar catchBar;

    private float fishY = 300;
    private float barY = 300;
    private float barSpeed = 400;
    private float catchProgress = 0;

    private float direction = 0;
    private float movementTimer = 0f;
    private final float DIRECTION_CHANGE_INTERVAL = 0.5f;


    private boolean isPerfect = true;
    private boolean caught = false;
    private float maxCatchTime = 10f;

    private Fish fish;
    private FishMovementType movementType;

    private static final Set<String> LEGENDARY_NAMES = Set.of("legend", "crimsonfish", "glacierfish", "angler");
    private Texture fishIconTexture;
    private Texture crownTexture;
    private Image fishIconImage;
    private Image crownImage;

    private float movementTypeTimer = 0f;
    private final float TYPE_CHANGE_INTERVAL = 1f;

    private void updateMovementType(float delta) {
        movementTypeTimer += delta;
        if (movementTypeTimer >= TYPE_CHANGE_INTERVAL) {
            movementTypeTimer = 0f;
            movementType = FishMovementType.randomBehavior();
        }
    }

    public FishingMiniGameScreen(Fish fish, FishMovementType type) {
        this.fish = fish;
        this.movementType = type;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = GameAssetManager.getInstance().getSkin();
        Gdx.input.setInputProcessor(stage);

        backgroundTexture = new Texture(Gdx.files.internal("textures/fishing/background.png"));
        fishTexture = new Texture(Gdx.files.internal("textures/fishing/fish.png"));
        greenBarTexture = new Texture(Gdx.files.internal("textures/fishing/green_bar.png"));

        Image bg = new Image(backgroundTexture);
        bg.setFillParent(true);
        stage.addActor(bg);

        fishImage = new Image(fishTexture);
        fishImage.setPosition(100, fishY);
        stage.addActor(fishImage);

        greenBar = new Image(greenBarTexture);
        greenBar.setSize(80, 150);
        greenBar.setPosition(90, barY);
        stage.addActor(greenBar);

        catchBar = new ProgressBar(0, 1, 0.01f, false, skin);
        catchBar.setSize(300, 30);
        catchBar.setPosition(100, 50);
        stage.addActor(catchBar);

        loadFishIconAndCrown();
    }

    private void loadFishIconAndCrown() {
        String fishName = fish.getName().toLowerCase();
        try {
            fishIconTexture = new Texture(Gdx.files.internal("textures/fishing/" + fishName + ".png"));
        } catch (Exception e) {
            fishIconTexture = new Texture(Gdx.files.internal("textures/fishing/fish.png"));
        }
        fishIconImage = new Image(fishIconTexture);
        fishIconImage.setSize(100, 100);
        fishIconImage.setPosition(Gdx.graphics.getWidth() / 2f - 50, Gdx.graphics.getHeight() - 120);
        stage.addActor(fishIconImage);

        if (LEGENDARY_NAMES.contains(fishName)) {
            crownTexture = new Texture(Gdx.files.internal("textures/fishing/crown.png"));
            crownImage = new Image(crownTexture);
            crownImage.setSize(50, 50);
            crownImage.setPosition(fishIconImage.getX() + 25, fishIconImage.getY() + 60);
            stage.addActor(crownImage);
        }
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.Q)) {
            GameClient.getInstance().setScreen(GameView.getInstance());
            return;
        }

        stage.act(delta);
        updateFish(delta);
        updateGreenBar(delta);
        updateCatchProgress(delta);
        updateMovementType(delta);
        stage.draw();
    }

    private void updateFish(float delta) {
        movementTimer += delta;

        if (movementTimer >= DIRECTION_CHANGE_INTERVAL) {
            movementTimer = 0;

            switch (movementType) {
                case MIXED -> {
                    int choice = MathUtils.random(0, 2);
                    if (choice == 0) direction = 5;
                    else if (choice == 1) direction = -5;
                    else direction = 0;
                }

                case SMOOTH -> {
                    if (MathUtils.randomBoolean(0.8f)) {
                        direction = direction;
                    } else {
                        int choice = MathUtils.random(0, 2);
                        if (choice == 0) direction = 5;
                        else if (choice == 1) direction = -5;
                        else direction = 0;
                    }
                }

                case SINKER -> direction = -8;
                case FLOATER -> direction = 8;
                case DART -> {
                    int choice = MathUtils.random(0, 2);
                    if (choice == 0) direction = 9;
                    else if (choice == 1) direction = -9;
                    else direction = 0;
                }
            }
        }

        fishY += direction * 50 * delta;
        fishY = MathUtils.clamp(fishY, 50, 850);
        fishImage.setY(fishY);
    }


    private void updateGreenBar(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            barY += barSpeed * delta;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            barY -= barSpeed * delta;
        }

        barY = MathUtils.clamp(barY, 50, 850);
        greenBar.setY(barY);
    }

    private void updateCatchProgress(float delta) {
        if (caught) return;

        float fishCenter = fishImage.getY() + fishImage.getHeight() / 2;
        float barBottom = greenBar.getY();
        float barTop = greenBar.getY() + greenBar.getHeight();

        boolean fishInside = fishCenter > barBottom && fishCenter < barTop;

        if (fishInside) {
            catchProgress += delta / maxCatchTime;
        } else {
            isPerfect = false;
            catchProgress -= delta / maxCatchTime;
        }

        catchProgress = MathUtils.clamp(catchProgress, 0, 1);
        catchBar.setValue(catchProgress);

        if (catchProgress >= 1f) {
            caught = true;

            if (isPerfect) {
                Player player = ClientGameController.player;
                player.setFishingExperience((int) (player.getFishingExperience() * 2.4));
                fish.upgradeQuality();
            }

            if (ClientGameController.player.getInventory().addToInventory(fish.getName(), 1)) {
                GameClient.send("updateInventory", List.of(fish.getName(), 1));
                ClientGameController.player.increaseFishingExperience(5);

                showResult(true);
            } else {
                showResult(false);
            }
        } else if (catchProgress <= 0f) {
            caught = true;
            showResult(false);
        }
    }

    private void showResult(boolean success) {
        Dialog dialog = new Dialog("Result", skin);
        dialog.text(success ? (isPerfect ? "Perfect Catch!" : "Fish Caught!") : "Fish Escaped!");
        dialog.button("OK", true);
        dialog.show(stage);
        dialog.setMovable(false);
        dialog.setModal(true);
        dialog.setPosition(Gdx.graphics.getWidth() / 2f - 100, Gdx.graphics.getHeight() / 2f);
        dialog.setSize(200, 150);

        stage.addAction(Actions.sequence(Actions.delay(2f), Actions.run(() -> {
            GameClient.getInstance().setScreen(GameView.getInstance());
        })));
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        stage.dispose();
        fishTexture.dispose();
        greenBarTexture.dispose();
        backgroundTexture.dispose();
        if (fishIconTexture != null) fishIconTexture.dispose();
        if (crownTexture != null) crownTexture.dispose();
    }
}
