package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.FishingMiniGameScreen;
import com.stardewValley.models.*;
import com.stardewValley.models.enums.FishMovementType;
import com.stardewValley.models.naturalResources.Tree;
import com.stardewValley.models.tools.*;

import java.util.HashMap;
import java.util.Map;


public class ToolGraphicsManager {
    private static final ToolGraphicsManager instance = new ToolGraphicsManager();
    private Stage stage;
    private Skin skin;
    private Player player;
    private final Map<String, Texture> toolTextures = new HashMap<>();
    private Image currentToolImage;
    private Table inventoryTable;
    private Table mainTable;
    private boolean visible = false;


    public static ToolGraphicsManager getInstance() {
        return instance;
    }

    public void init(Stage stage, Skin skin, Player player) {
        this.stage = stage;
        this.skin = skin;
        this.player = player;
        loadToolIcons();
        createInventoryUI();
    }

    private void loadToolIcons() {
        String[] tools = {"hoe", "axe", "pickaxe", "watering_can", "scythe", "milk_pail", "shear", "bamboo_pole" , "fiberglass_rod" , "iridium_rod", "training_rod"};
        for (String name : tools) {
            toolTextures.put(name, new Texture(Gdx.files.internal("textures/tools/" + name + ".png")));
        }
    }

    private void createInventoryUI() {
        Table main = new Table();
        main.top().left().pad(10);
        main.setFillParent(true);

        Label title = new Label("Tools:", skin);
        main.add(title).left().row();

        inventoryTable = new Table();
        for (GameObject obj : player.getInventory().getDaraiy().keySet()) {
            if (obj instanceof Tool || obj instanceof FishingPole) {
                GameObject toolLike = obj;
                String name = toolLike.getName().toLowerCase().replace(" ", "_");
                Texture texture = toolTextures.get(name);


                ImageButton button = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture)));

                button.addListener(new ClickListener() {
                    public void clicked(InputEvent event, float x, float y) {
                        player.setCurrentItem(toolLike);
                        currentToolImage.setDrawable(new TextureRegionDrawable(new TextureRegion(texture)));
                        showTooltip("Equipped: " + toolLike.getName());
                    }
                });

                System.out.println("Adding button for: " + name);
                inventoryTable.add(button).pad(10).size(64);
            }

        }
        main.add(inventoryTable).left().row();

        main.add(new Label("Current Tool:", skin)).left().padTop(10).row();
        currentToolImage = new Image(new Texture(Gdx.files.internal("textures/tools/hoe.png")));
        main.add(currentToolImage).size(64).pad(5).left();

        this.mainTable = main;
        main.setVisible(false);

        stage.addActor(mainTable);

    }



    public void useTool(int direction) {
        GameObject currentItem = player.getCurrentItem();
        Tile tile = player.getTile(direction);

        if (currentItem instanceof Tool tool) {
            Result result = tool.use(direction);
            showTooltip(result.getMessage());
        } else if (currentItem instanceof FishingPole) {
            if (!tile.getGround().equals(Ground.WATER)){
                showTooltip("no water here");
                return;
            }
            GameClient.getInstance().setScreen(new FishingMiniGameScreen(ObjectsRegistry.getRandomFish(ClientGameController.game.getDateAndTime().getCurrentSeason(),player), FishMovementType.randomBehavior()));
            showTooltip("Started fishing!");
        } else {
            showTooltip("No usable tool equipped.");
        }

    }


    private void showTooltip(String msg) {
        Label label = new Label(msg, skin);
        label.setPosition(30, 30);
        label.getColor().a = 0;
        label.addAction(Actions.sequence(
            Actions.fadeIn(0.3f),
            Actions.delay(1.8f),
            Actions.fadeOut(0.5f),
            Actions.removeActor()
        ));
        stage.addActor(label);
    }


    public void toggleToolMenu() {
        if (mainTable != null) {
            visible = !visible;
            mainTable.setVisible(visible);

            if (visible) {
                    refreshInventoryUI();
                    stage.setKeyboardFocus(mainTable);

            }
        }
    }



    private void playToolAnimation(Tool tool) {
        // TODO: Optional animation
    }

    public boolean isClickOnToolUI(int screenX, int screenY) {
        if (mainTable == null || !mainTable.isVisible()) return false;

        Vector2 stageCoords = stage.screenToStageCoordinates(new Vector2(screenX, screenY));
        return mainTable.hit(stageCoords.x, stageCoords.y, true) != null;
    }

    public void refreshInventoryUI() {
        inventoryTable.clear();

        for (GameObject obj : player.getInventory().getDaraiy().keySet()) {
            if (obj instanceof Tool || obj instanceof FishingPole) {
                GameObject toolLike = obj;
                String name = toolLike.getName().toLowerCase().replace(" ", "_");

                Texture texture = toolTextures.getOrDefault(name, new Texture(Gdx.files.internal("textures/tools/none.png")));

                ImageButton button = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture)));

                button.addListener(new ClickListener() {
                    public void clicked(InputEvent event, float x, float y) {
                        player.setCurrentItem(toolLike);
                        currentToolImage.setDrawable(new TextureRegionDrawable(new TextureRegion(texture)));
                        showTooltip("Equipped: " + toolLike.getName());
                    }
                });

                inventoryTable.add(button).pad(5).size(64);
            }
        }
    }



}
