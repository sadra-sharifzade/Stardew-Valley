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
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.models.Artisan;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.Player;
import com.stardewValley.models.livingThing.NPC;
import com.stardewValley.models.livingThing.Quest;

import java.util.List;

import static com.badlogic.gdx.scenes.scene2d.ui.Table.Debug.table;
import static com.stardewValley.client.views.GameView.pauseGame;

public class MenuWindow extends Window {
    private final Player player;
    private Table currentTab;
    private final Skin skin;

    public Table getCurrentTab() {return currentTab;}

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
        setSize(1000, 600);
        pad(15);
        defaults().pad(5);
    }

    private void createTabButtons() {
        Table tabBar = new Table();

        TextButton inventoryBtn = new TextButton("Inventory", skin);
        TextButton skillsBtn = new TextButton("Skills", skin);
        TextButton socialBtn = new TextButton("Social", skin);
        TextButton mapBtn = new TextButton("Map", skin);
        TextButton questBtn = new TextButton("Quest", skin);


        inventoryBtn.addListener(createTabListener(this::showInventoryTab));
        skillsBtn.addListener(createTabListener(this::showSkillsTab));
        socialBtn.addListener(createTabListener(this::showSocialTab));
        mapBtn.addListener(createTabListener(this::showMapTab));
        questBtn.addListener(createTabListener(this::showQuestTab));

        tabBar.add(inventoryBtn).width(250).pad(5);
        tabBar.add(skillsBtn).width(150).pad(5);
        tabBar.add(socialBtn).width(150).pad(5);
        tabBar.add(mapBtn).width(150).pad(5);
        tabBar.add(questBtn).width(150).pad(5);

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
                GameView.showMiniMap = false;
                setVisible(false);
                getStage().unfocus(MenuWindow.this);
            }
        });
        add(closeBtn).colspan(2).padBottom(5);
    }

    private void showInventoryTab() {
        currentTab.clear();
        GameView.showMiniMap = false;
        currentTab.defaults().pad(5).fillX();

        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);
            addInventoryItem(item, quantity);
        }

    }

    private void addInventoryItem(GameObject item, int quantity) {
        Table itemRow = new Table();

        Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
        itemRow.add(icon).size(40).padRight(10);

        itemRow.add(new Label(item.getName(), skin)).width(200).left();
        itemRow.add(new Label("x" + quantity, skin)).width(60).right();

        ImageButton removeButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(GameAssetManager.getInstance().getTrashTexture())));
        removeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                player.getInventory().getDaraiy().remove(item);
                GameClient.send("updateInventory", List.of(item.getName(), -quantity));
                showInventoryTab();
            }
        });
        itemRow.add(removeButton).size(40);

        ImageButton refrigeratorButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(GameAssetManager.getInstance().getFridgeTexture())));
        refrigeratorButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if(item.isEatable()) {
                    player.getInventory().getDaraiy().remove(item);
                    player.addToRefrigerator(item, quantity);
                    GameClient.send("updateInventory", List.of(item.getName(), -quantity));
                    showInventoryTab();
                }
                else {
                    showErrorDialog();
                }
            }
        });
        itemRow.add(refrigeratorButton).size(40);

        ImageButton eatButton = new ImageButton(new TextureRegionDrawable(new TextureRegion(GameAssetManager.getInstance().getEatTexture())));
        eatButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                    player.setCurrentItem(item);
                    player.setShowNearbyFreeTiles(item instanceof Artisan);
            }
        });
        itemRow.add(eatButton).size(40);

        // Tooltip
        TextTooltip tooltip = new TextTooltip(
            item.getName() + "\nValue: " + item.getSellPrice() + "$",
            skin
        );
        itemRow.addListener(tooltip);

        currentTab.add(itemRow).fillX().row();
    }

    private void showSkillsTab() {
        currentTab.clear();
        GameView.showMiniMap = false;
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

        skillRow.add(new Label(name + ": Level " + level, skin)).left().expandX();

        ProgressBar progress = new ProgressBar(0, 100, 1, false, skin);
        progress.setValue(level % 4);
        skillRow.add(progress).width(200).padLeft(20);

        TextTooltip tooltip = new TextTooltip(description, skin);
        skillRow.addListener(tooltip);

        currentTab.add(skillRow).fillX().row();
    }

    private void showSocialTab() {
        currentTab.clear();
        GameView.showMiniMap = false;
        currentTab.defaults().pad(5).fillX();
        Label nameCol = new Label("Name", skin);
        Label pointsCol = new Label("Points", skin);
        Label levelCol = new Label("Level", skin);
        currentTab.add(nameCol).fillX().expandX();
        currentTab.add(pointsCol).fillX();
        currentTab.add(levelCol).fillX().row();
        player.getNpcFriendships().forEach((npc, points) -> {
            Label name = new Label(npc, skin);
            currentTab.add(name).expandX().padRight(10);
            currentTab.add(new Label(player.getNpcFriendships().get(npc).toString(), skin)).fillX();
            currentTab.add(new Label(String.valueOf(player.getNpcFriendships().get(npc)/200), skin)).fillX().row();

        });
    }



    private void showMapTab() {
        currentTab.clear();
        GameView.showMiniMap = true;
    }
    private void showQuestTab() {
        currentTab.clear();
        GameView.showMiniMap = false;
        currentTab.add(new Label("Active Quests:", skin, "title")).colspan(3).center().padTop(20).row();
        for (String quest : player.getActiveQuests()) {
            Label questLabel = new Label(quest, skin);
            TextTooltip tooltip = new TextTooltip(NPC.getQuestDescription(quest), skin);
            questLabel.addListener(tooltip);
            currentTab.add(questLabel).center().pad(5);
            String status = NPC.getQuestStatus(quest);
            if (status.isEmpty()) {
                if (player.hasAcceptedQuests(quest)) {
                    currentTab.add(new Label("accepted", skin)).center().pad(5);
                    TextButton finishButton = new TextButton("Finish", skin);
                    finishButton.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            Quest doneQuest = NPC.getQuest(quest);
                            if(player.getInventory().hasItem(doneQuest.getRequirement().getItem(),doneQuest.getRequirement().getQuantity())){
                                if (!doneQuest.getReward().getItem().equals("money")) {
                                    player.getInventory().removeFromInventory(doneQuest.getRequirement().getItem(),doneQuest.getRequirement().getQuantity());
                                    player.getInventory().addToInventory(doneQuest.getReward().getItem(),doneQuest.getReward().getQuantity());
                                    GameClient.send("updateInventory", List.of(doneQuest.getReward().getItem(),doneQuest.getReward().getQuantity()));
                                    NPC.endQuest(quest,player.getUsername());
                                    GameView.showNotif("You got " + doneQuest.getReward().getQuantity() + " " + doneQuest.getReward().getItem() + "s");
                                } else {
                                    player.setMoney(player.getMoney()+doneQuest.getReward().getQuantity());
                                    GameView.showNotif("You got " + doneQuest.getReward().getQuantity() + "$");
                                    //TODO update scoreboard
                                }
                                GameClient.send("questDone",List.of(quest,player.getUsername()));
                                showQuestTab();
                            } else {
                                GameView.showNotif("You don't have the requirements!");
                            }
                        }
                    });
                    currentTab.add(finishButton).right().pad(5).row();
                } else{
                    currentTab.add(new Label("undone", skin)).center().pad(5);
                    TextButton acceptButton = new TextButton("Accept", skin);
                    acceptButton.addListener(new ClickListener() {
                        @Override
                        public void clicked(InputEvent event, float x, float y) {
                            player.addAcceptedQuest(quest);
                            showQuestTab();
                        }
                    });
                    currentTab.add(acceptButton).right().pad(5).row();
                }
            } else if (status.equals(player.getUsername())){
                currentTab.add(new Label("done by You", skin)).center().pad(5).row();
            } else {
                currentTab.add(new Label("done by "+ status, skin)).center().pad(5).row();
            }
        }
    }

    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth()) / 2,
            (getStage().getHeight() - getHeight()) / 2
        );
    }

    private void showErrorDialog() {
        Dialog dialog = new Dialog("Error", skin) {
            @Override
            protected void result(Object object) {
                this.remove();
            }
        };

        dialog.text("it's not a food");
        dialog.button("OK", true);
        dialog.show(getStage());
        dialog.setSize(650, 200);
        dialog.setPosition(
            (getStage().getWidth() - dialog.getWidth()) / 2,
            (getStage().getHeight() - dialog.getHeight()) / 2
        );
    }
}
