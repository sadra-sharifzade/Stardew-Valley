package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.controllers.GameMenuController;
import com.stardewValley.models.*;
import org.checkerframework.framework.qual.EnsuresQualifier;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.stardewValley.client.controllers.PlayerController.game;

public class CraftingWindow extends Window {
    private final Player player;
    private final Skin skin;
    private Table currentTab;

    public CraftingWindow(Player player, Skin skin) {
        super("CRAFTING", skin);
        this.player = player;
        this.skin = skin;
        setupWindow();
        createContentArea();
        populateItems();
    }

    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth()) / 2,
            (getStage().getHeight() - getHeight()) / 2
        );
    }

    private void setupWindow() {
        setModal(false);
        setMovable(false);
        setResizable(false);
        setSize(800, 400);
        pad(15);
        defaults().pad(5);
    }

    private void createContentArea() {
        currentTab = new Table();
        ScrollPane scrollPane = new ScrollPane(currentTab, skin);
        scrollPane.setFadeScrollBars(false);
        add(scrollPane).colspan(2).expand().fill().pad(10).row();
    }

    private void populateItems() {
        currentTab.clear();
        currentTab.defaults().pad(8).size(80); // اندازه هر سلول
        currentTab.pad(10);

        // فرض کنید یک آرایه از Texture آیتم‌ها دارید
        Texture[] itemTextures = new Texture[21];
        String[] itemNames = new String[21];
        // TODO: اینجا textureهای آیتم‌ها را لود کنید (مثلاً از AssetManager)
        // آیتم 0: Cherry Bomb
        GameObject cherryBomb = ObjectsRegistry.create("cherry bomb");
        itemNames[0] = "cherry bomb";
        itemTextures[0] = cherryBomb.getSprite().getTexture();

// آیتم 1: Bomb
        GameObject bomb = ObjectsRegistry.create("bomb");
        itemNames[1] = "bomb";
        itemTextures[1] = bomb.getSprite().getTexture();

// آیتم 2: Mega Bomb
        GameObject megaBomb = ObjectsRegistry.create("mega bomb");
        itemTextures[2] = megaBomb.getSprite().getTexture();
        itemNames[2] = "mega bomb";

// آیتم 3: Sprinkler
        GameObject sprinkler = ObjectsRegistry.create("sprinkler");
        itemTextures[3] = sprinkler.getSprite().getTexture();
        itemNames[3] = "sprinkler";

// آیتم 4: Quality Sprinkler
        GameObject qualitySprinkler = ObjectsRegistry.create("quality sprinkler");
        itemTextures[4] = qualitySprinkler.getSprite().getTexture();
        itemNames[4] = "quality sprinkler";

// آیتم 5: Iridium Sprinkler
        GameObject iridiumSprinkler = ObjectsRegistry.create("iridium sprinkler");
        itemTextures[5] = iridiumSprinkler.getSprite().getTexture();
        itemNames[5] = "iridium sprinkler";

// آیتم 6: Charcoal Kiln
        GameObject charcoalKiln = ObjectsRegistry.create("charcoal kiln");
        itemTextures[6] = charcoalKiln.getSprite().getTexture();
        itemNames[6] = "charcoal kiln";

// آیتم 7: Furnace
        GameObject furnace = ObjectsRegistry.create("furnace");
        itemTextures[7] = furnace.getSprite().getTexture();
        itemNames[7] = "furnace";

// آیتم 8: Scarecrow
        GameObject scarecrow = ObjectsRegistry.create("scarecrow");
        itemTextures[8] = scarecrow.getSprite().getTexture();
        itemNames[8] = "scarecrow";

// آیتم 9: Deluxe Scarecrow
        GameObject deluxeScarecrow = ObjectsRegistry.create("deluxe scarecrow");
        itemTextures[9] = deluxeScarecrow.getSprite().getTexture();
        itemNames[9] = "deluxe scarecrow";

// آیتم 10: Bee House
        GameObject beeHouse = ObjectsRegistry.create("bee house");
        itemTextures[10] = beeHouse.getSprite().getTexture();
        itemNames[10] = "bee house";

// آیتم 11: Cheese Press
        GameObject cheesePress = ObjectsRegistry.create("cheese press");
        itemTextures[11] = cheesePress.getSprite().getTexture();
        itemNames[11] = "cheese press";

// آیتم 12: Keg
        GameObject keg = ObjectsRegistry.create("keg");
        itemTextures[12] = keg.getSprite().getTexture();
        itemNames[12] = "keg";

// آیتم 13: Loom
        GameObject loom = ObjectsRegistry.create("loom");
        itemTextures[13] = loom.getSprite().getTexture();
        itemNames[13] = "loom";

// آیتم 14: Mayonnaise Machine
        GameObject mayoMachine = ObjectsRegistry.create("mayonnaise machine");
        itemTextures[14] = mayoMachine.getSprite().getTexture();
        itemNames[14] = "mayonnaise machine";

// آیتم 15: Oil Maker
        GameObject oilMaker = ObjectsRegistry.create("oil maker");
        itemTextures[15] = oilMaker.getSprite().getTexture();
        itemNames[15] = "oil maker";

// آیتم 16: Preserves Jar
        GameObject preservesJar = ObjectsRegistry.create("preserves jar");
        itemTextures[16] = preservesJar.getSprite().getTexture();
        itemNames[16] = "preserves jar";

// آیتم 17: Dehydrator
        GameObject dehydrator = ObjectsRegistry.create("dehydrator");
        itemTextures[17] = dehydrator.getSprite().getTexture();
        itemNames[17] = "dehydrator";

// آیتم 18: Grass Starter
        GameObject grassStarter = ObjectsRegistry.create("grass starter");
        itemTextures[18] = grassStarter.getSprite().getTexture();
        itemNames[18] = "grass starter";

// آیتم 19: Fish Smoker
        GameObject fishSmoker = ObjectsRegistry.create("fish smoker");
        itemTextures[19] = fishSmoker.getSprite().getTexture();
        itemNames[19] = "fish smoker";
// آیتم 20: Mystic Tree Seed
        GameObject mysticTreeSeed = ObjectsRegistry.create("mystic tree seeds");
        itemTextures[20] = mysticTreeSeed.getSprite().getTexture();
        itemNames[20] = "mystic tree seeds";

        for (int i = 0; i < 21; i++) {
            // ساخت ImageButton با تصویر آیتم
            ImageButton itemButton = createItemButton(itemTextures[i], itemNames[i]);

            // اضافه کردن کلیک‌لیسنر
            final int itemIndex = i;
            itemButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    System.out.println(itemIndex);
                    craftItem(itemNames[itemIndex]);

                }
            });

            currentTab.add(itemButton);

            // بعد از هر 3 آیتم، به خط جدید برو
            if ((i + 1) % 7 == 0) {
                currentTab.row();
            }
        }
    }


    private ImageButton createItemButton(Texture itemTexture, String itemName) {
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp = new TextureRegionDrawable(new TextureRegion(itemTexture));
        ImageButton button = new ImageButton(style);

        Optional<Recipe> recipeOpt = Recipe.getByName(itemName);
        String infoText = "LOCKED\n" + recipeOpt.map(Recipe::getInfo)
            .orElse("No information available");
        for (Recipe recipe : player.getGainedCraftingRecipes()) {
            if (recipe.getResult().equals(itemName)) {
                infoText = "UNLOCKED\n" + recipeOpt.map(Recipe::getInfo)
                    .orElse("No information available");
            }
        }

        // ساخت tooltip با پس‌زمینه رنگی ساده
        Table tooltip = new Table();
        tooltip.setBackground(new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal("textures/white.png")))));
        tooltip.getColor().set(0, 0, 0, 0.7f); // رنگ مشکی با شفافیت 70%
        tooltip.add(new Label(infoText, skin)).pad(10);
        tooltip.pack();
        tooltip.setVisible(false);

        button.addListener(new ClickListener() {
            @Override
            public void enter(InputEvent event, float x, float y, int pointer, Actor fromActor) {
                // مختصات ماوس رو بگیر
                float mouseX = Gdx.input.getX();
                float mouseY = Gdx.graphics.getHeight() - Gdx.input.getY(); // تبدیل به مختصات صحیح

                // نمایش tooltip نزدیک ماوس (مثلاً 20 پیکسل پایین‌تر)
                tooltip.setPosition(mouseX, mouseY - 20);
                button.getStage().addActor(tooltip);
                tooltip.setVisible(true);
            }

            @Override
            public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                tooltip.setVisible(false);
                tooltip.remove();
            }
        });

        return button;
    }

    public void craftItem(String itemName) {
        if (player.getInventory().getDaraiy().size() >=
                player.getInventory().getType().getSize()) {
            showErrorDialog("You have no space in your inventory!");
            return;
        }

        for (Recipe recipe : player.getGainedCraftingRecipes()) {
            if (recipe.getResult().equals(itemName)) {
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    if (!player.getInventory().hasItem(ingredientName, requiredQuantity)) {
                        showErrorDialog("You don't have enough " + ingredientName + "!");
                        return;
                    }
                }
                int energy = player.getEnergy();
                if (energy < 2 || player.getTurnEnergy() + 2 > 50) {
                    showErrorDialog("Not enough energy!");
                    return;
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    player.getInventory().removeFromInventory(ingredientName, requiredQuantity);
                    GameClient.send("updateInventory", List.of(ingredientName, -requiredQuantity));
                }

                if (!player.getInventory().addToInventory(recipe.getResult(), 1)) {
                    showErrorDialog("Inventory is full!");
                    return;
                }
                player.increaseEnergy(-2);
                showErrorDialog("You successfully crafted " + recipe.getResult() + "!");
                GameClient.send("updateInventory", List.of(recipe.getResult(), 1));
                return;
            }
        }

        showErrorDialog("You don't have the recipe for " + itemName + "!");
    }

    private void showErrorDialog(String message) {
        Dialog dialog = new Dialog("Error", skin) {
            @Override
            protected void result(Object object) {
                // وقتی کاربر OK را زد
                this.hide();
            }
        };

        dialog.text(message);
        dialog.button("OK", true);
        dialog.show(getStage());
        dialog.setSize(650, 200);
        dialog.setPosition(
                (getStage().getWidth() - dialog.getWidth()) / 2,
                (getStage().getHeight() - dialog.getHeight()) / 2
        );
    }

}
