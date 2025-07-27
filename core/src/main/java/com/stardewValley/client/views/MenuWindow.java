package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;

import static com.badlogic.gdx.scenes.scene2d.ui.Table.Debug.table;
import static com.stardewValley.client.views.GameView.pauseGame;

public class MenuWindow extends Window {
    private final Player player;
    private Table currentTab;
    private final Skin skin;

    public MenuWindow(Player player, Skin skin) {
        super("Player Menu", skin);
        this.player = player;
        this.skin = skin;

        setupWindow();
        createTabButtons();
        createContentArea();
        createCloseButton();
    }

    private void setupWindow() {
        setModal(true);
        setMovable(false);
        setResizable(false);
        setSize(800, 600);
        pad(15);
        defaults().pad(5);
    }

    private void createTabButtons() {
        Table tabBar = new Table();

        TextButton inventoryBtn = new TextButton("Inventory", skin);
        TextButton skillsBtn = new TextButton("Skills", skin);
        TextButton socialBtn = new TextButton("Social", skin);
        TextButton mapBtn = new TextButton("Map", skin);


        inventoryBtn.addListener(createTabListener(this::showInventoryTab));
        skillsBtn.addListener(createTabListener(this::showSkillsTab));
        socialBtn.addListener(createTabListener(this::showSocialTab));
        mapBtn.addListener(createTabListener(this::showMapTab));

        tabBar.add(inventoryBtn).width(150).pad(5);
        tabBar.add(skillsBtn).width(150).pad(5);
        tabBar.add(socialBtn).width(150).pad(5);
        tabBar.add(mapBtn).width(150).pad(5);

        add(tabBar).colspan(2).row();
    }

    private ChangeListener createTabListener(Runnable tabAction) {
        return new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                tabAction.run();
            }
        };
    }

    private void createContentArea() {
        currentTab = new Table();
        ScrollPane scrollPane = new ScrollPane(currentTab, skin);
        scrollPane.setFadeScrollBars(false);
        add(scrollPane).colspan(2).expand().fill().pad(10).row();
    }

    private void createCloseButton() {
        TextButton closeBtn = new TextButton("Close (ESC)", skin);
        closeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                setVisible(false);
                getStage().unfocus(MenuWindow.this);
            }
        });
        add(closeBtn).colspan(2).padBottom(5);
    }

    private void showInventoryTab() {
        currentTab.clear();
        currentTab.defaults().pad(5).fillX();

        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);
            addInventoryItem(item, quantity);
        }

    }

    private void addInventoryItem(GameObject item, int quantity) {
        Table itemRow = new Table();

        Texture iconTexture = new Texture(Gdx.files.internal("textures/fiber.png"));
        Image icon = new Image(new TextureRegionDrawable(new TextureRegion(iconTexture)));
        itemRow.add(icon).size(40).padRight(10);

        itemRow.add(new Label(item.getName(), skin)).width(200).left();
        itemRow.add(new Label("x" + quantity, skin)).width(60).right();

        Texture trashTexture = new Texture(Gdx.files.internal("textures/trash.png"));
        ImageButton removeButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(trashTexture)));
        removeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                player.getInventory().getDaraiy().remove(item);
                showInventoryTab();
            }
        });
        itemRow.add(removeButton).size(40);

        // Tooltip
        TextTooltip tooltip = new TextTooltip(
            item.getName() + "\nValue: " + item.getAmount() + "g",
            skin
        );
        itemRow.addListener(tooltip);

        currentTab.add(itemRow).fillX().row();
    }

    private void showSkillsTab() {
        currentTab.clear();
        currentTab.defaults().pad(10).fillX();

        addSkillRow("Farming", player.getFarmLevel(),
            "Grow crops and animals\nLevel Bonus: +5% crop quality");

        addSkillRow("Mining", player.getMineLevel(),
            "Break rocks and find ores\nLevel Bonus: +10% ore yield");

        addSkillRow("Foraging", player.getNatureLevel(),
            "Gather wild plants\nLevel Bonus: Chance for double harvest");

        addSkillRow("Fishing", player.getFishingLevel(),
            "Catch fish and treasures\nLevel Bonus: Larger fishing bar");
    }

    private void addSkillRow(String name, int level, String description) {
        Table skillRow = new Table();

        // Skill name and level
        skillRow.add(new Label(name + ": Level " + level, skin)).left().expandX();

        // Progress bar
        ProgressBar progress = new ProgressBar(0, 100, 1, false, skin);
        progress.setValue(level % 100);
        skillRow.add(progress).width(200).padLeft(20);

        // Tooltip
        TextTooltip tooltip = new TextTooltip(description, skin);
        skillRow.addListener(tooltip);

        currentTab.add(skillRow).fillX().row();
    }

    private void showSocialTab() {
        currentTab.clear();
        currentTab.defaults().pad(5).fillX();

        // NPC relationships
        player.getNpcFriendships().forEach((npc, points) -> {
            Table npcRow = new Table();

            // NPC portrait
            Image portrait = new Image(skin, "default-npc"); // Replace with actual texture
            npcRow.add(portrait).size(50).padRight(10);

            // NPC name
            npcRow.add(new Label(npc.getName(), skin)).width(150).left();

            // Hearts (1 heart = 200 points)
            int hearts = points / 200;
            npcRow.add(new Label(getHeartsString(hearts), skin));

            // Tooltip
            TextTooltip tooltip = new TextTooltip(
                "Friendship: " + hearts + "/10 hearts\nLoves: " + npc.getFavorites(),
                skin);
            npcRow.addListener(tooltip);

            currentTab.add(npcRow).fillX().row();
        });
    }

    private String getHeartsString(int hearts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(i < hearts ? "♥" : "♡");
        }
        return sb.toString();
    }

    private void showMapTab() {
        currentTab.clear();

        // Map image
//        Image map = new Image(skin, "maps/2.png"); // Replace with actual texture
//        currentTab.add(map).size(400, 400).row();

        // Quests
        currentTab.add(new Label("Active Quests:", skin, "title")).left().padTop(20).row();
        for (String quest : player.getActiveQuests()) {
            currentTab.add(new Label("- " + quest, skin)).left().row();
        }
    }

    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth()) / 2,
            (getStage().getHeight() - getHeight()) / 2
        );
    }
}
