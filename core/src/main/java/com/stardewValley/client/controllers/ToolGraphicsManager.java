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
import com.stardewValley.models.*;
import com.stardewValley.models.livingThing.Animal;
import com.stardewValley.models.naturalResources.Tree;
import com.stardewValley.models.naturalResources.Crop;
import com.stardewValley.models.naturalResources.ForagingCrops;
import com.stardewValley.models.tools.*;

import java.util.HashMap;
import java.util.Map;

import static com.stardewValley.client.views.GameView.hudStage;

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
        String[] tools = {"hoe", "axe", "pickaxe", "watering_can", "scythe", "milk_pail", "shear"};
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
            if (obj instanceof Tool tool) {
                String name = tool.getName().toLowerCase().replace(" ", "_");
                Texture texture = toolTextures.getOrDefault(name, new Texture(Gdx.files.internal("textures/tools/none.png")));
                ImageButton button = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture)));
                button.addListener(new ClickListener() {
                    public void clicked(InputEvent event, float x, float y) {
                        player.setCurrentItem(tool);
                        currentToolImage.setDrawable(new TextureRegionDrawable(new TextureRegion(texture)));
                        showTooltip("Equipped: " + tool.getName());
                    }
                });
                button.getImageCell().size(64, 64);
                inventoryTable.add(button).pad(10);

            }
        }
        main.add(inventoryTable).left().row();

        main.add(new Label("Current Tool:", skin)).left().padTop(10).row();
        currentToolImage = new Image(new Texture(Gdx.files.internal("textures/tools/none.png")));
        main.add(currentToolImage).size(64).pad(5).left();

        this.mainTable = main;
        main.setVisible(false);

        stage.addActor(mainTable);

    }

    public void useTool(int direction) {
        GameObject currentItem = player.getCurrentItem();
        if (!(currentItem instanceof Tool tool)) {
            showTooltip("No tool equipped.");
            return;
        }

        Tile tile = player.getTile(direction);
        if (tile == null) {
            showTooltip("Invalid tile.");
            return;
        }

        boolean used = false;

        if (tool instanceof Tool tool1){
            Result result = tool1.use(direction);
            used=result.isSuccess();
            showTooltip(result.getMessage());
        }
//        if (tool instanceof Hoe hoe) {
//            used = tryUseHoe(hoe, tile);
//        } else if (tool instanceof Axe axe) {
//            used = tryUseAxe(axe, tile);
//        } else if (tool instanceof Pickaxe pickaxe) {
//            used = tryUsePickaxe(pickaxe, tile);
//        } else if (tool instanceof WateringCan can) {
//            used = tryUseWateringCan(can, tile);
//        } else if (tool instanceof MilkPail pail) {
//            used = tryUseMilkPail(pail, tile);
//        } else if (tool instanceof Shear shear) {
//            used = tryUseShear(shear, tile);
//        } else if (tool instanceof Scythe scythe) {
//            used = tryUseScythe(scythe, tile);
//        }

        if (used) {
            playToolAnimation(tool);
            updateEnergyUI();
        }
    }

    private boolean tryUseHoe(Hoe hoe, Tile tile) {
        if (!tile.getGameObject().getName().equals("empty") || tile.getGround() != Ground.SOIL) {
            showTooltip("Only usable on empty soil.");
            return false;
        }
        if (!player.increaseEnergy(-hoe.getEnergy(player))) {
            showTooltip("Not enough energy.");
            return false;
        }
        tile.setGround(Ground.PLOWED_SOIL);
        showTooltip("Plowed ground.");
        return true;
    }

    private boolean tryUseAxe(Axe axe, Tile tile) {
        GameObject obj = tile.getGameObject();
        if (obj instanceof Tree) {
            player.getInventory().addToInventory("wood", 3);
            tile.setGameObject(ObjectsRegistry.create("empty"));
            player.increaseForagingExperience(10);
            player.increaseEnergy(-axe.getEnergy(player));
            showTooltip("Chopped tree.");
            return true;
        }
        showTooltip("Nothing to chop.");
        player.increaseEnergy(-axe.getFailedEnergy(player));
        return false;
    }

    private boolean tryUsePickaxe(Pickaxe pickaxe, Tile tile) {
//        return pickaxe.use(player.getDirection()).isSuccess();
        return false;
    }

    private boolean tryUseWateringCan(WateringCan can, Tile tile) {
//        return can.use(player.getDirection()).isSuccess();
        return false;
    }

    private boolean tryUseMilkPail(MilkPail pail, Tile tile) {
//        return pail.use(player.getDirection()).isSuccess();
        return false;
    }

    private boolean tryUseShear(Shear shear, Tile tile) {
//        return shear.use(player.getDirection()).isSuccess();
        return false;
    }

    private boolean tryUseScythe(Scythe scythe, Tile tile) {
//        return scythe.use(player.getDirection()).isSuccess();
        return false;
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
        // TODO: Optional animation or sound
    }

    private void updateEnergyUI() {
        // TODO: Hook your energy bar update here
    }

    public boolean isClickOnToolUI(int screenX, int screenY) {
        if (mainTable == null || !mainTable.isVisible()) return false;

        Vector2 stageCoords = stage.screenToStageCoordinates(new Vector2(screenX, screenY));
        return mainTable.hit(stageCoords.x, stageCoords.y, true) != null;
    }

    public void refreshInventoryUI() {
        inventoryTable.clear();

        for (GameObject obj : player.getInventory().getDaraiy().keySet()) {
            if (obj instanceof Tool tool) {
                String name = tool.getName().toLowerCase().replace(" ", "_");
                Texture texture = toolTextures.getOrDefault(name, new Texture(Gdx.files.internal("textures/tools/none.png")));
                ImageButton button = new ImageButton(new TextureRegionDrawable(new TextureRegion(texture)));

                button.addListener(new ClickListener() {
                    public void clicked(InputEvent event, float x, float y) {
                        player.setCurrentItem(tool);
                        currentToolImage.setDrawable(new TextureRegionDrawable(new TextureRegion(texture)));
                        showTooltip("Equipped: " + tool.getName());
                    }
                });

                inventoryTable.add(button).pad(5).size(64);
            }
        }
    }


}
