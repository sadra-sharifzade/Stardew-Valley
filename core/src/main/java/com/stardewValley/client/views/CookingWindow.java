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

public class CookingWindow extends Window {
    private final Player player;
    private final Skin skin;
    private Table currentTab;

    public CookingWindow(Player player, Skin skin) {
        super("COOKING", skin);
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
        setSize(950, 400);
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
        Texture[] itemTextures = new Texture[24];
        String[] itemNames = new String[24];
        // TODO: اینجا textureهای آیتم‌ها را لود کنید (مثلاً از AssetManager)


// آیتم 0: Seafoam Pudding
        GameObject seafoamPudding = ObjectsRegistry.create("seafoam pudding");
        itemTextures[0] = seafoamPudding.getSprite().getTexture();
        itemNames[0] = "seafoam pudding";

// آیتم 1: Miner's Treat
        GameObject minersTreat = ObjectsRegistry.create("miner's treat");
        itemTextures[1] = minersTreat.getSprite().getTexture();
        itemNames[1] = "miner's treat";

// آیتم 2: Fried Egg
        GameObject friedEgg = ObjectsRegistry.create("fried egg");
        itemTextures[2] = friedEgg.getSprite().getTexture();
        itemNames[2] = "fried egg";

// آیتم 3: Baked Fish
        GameObject bakedFish = ObjectsRegistry.create("baked fish");
        itemTextures[3] = bakedFish.getSprite().getTexture();
        itemNames[3] = "baked fish";

// آیتم 4: Salad
        GameObject salad = ObjectsRegistry.create("salad");
        itemTextures[4] = salad.getSprite().getTexture();
        itemNames[4] = "salad";

// آیتم 5: Omelet
        GameObject omelet = ObjectsRegistry.create("omelet");
        itemTextures[5] = omelet.getSprite().getTexture();
        itemNames[5] = "omelet";

// آیتم 6: Pumpkin Pie
        GameObject pumpkinPie = ObjectsRegistry.create("pumpkin pie");
        itemTextures[6] = pumpkinPie.getSprite().getTexture();
        itemNames[6] = "pumpkin pie";

// آیتم 7: Spaghetti
        GameObject spaghetti = ObjectsRegistry.create("spaghetti");
        itemTextures[7] = spaghetti.getSprite().getTexture();
        itemNames[7] = "spaghetti";

// آیتم 8: Pizza
        GameObject pizza = ObjectsRegistry.create("pizza");
        itemTextures[8] = pizza.getSprite().getTexture();
        itemNames[8] = "pizza";

// آیتم 9: Tortilla
        GameObject tortilla = ObjectsRegistry.create("tortilla");
        itemTextures[9] = tortilla.getSprite().getTexture();
        itemNames[9] = "tortilla";

// آیتم 10: Maki Roll
        GameObject makiRoll = ObjectsRegistry.create("maki roll");
        itemTextures[10] = makiRoll.getSprite().getTexture();
        itemNames[10] = "maki roll";

// آیتم 11: Triple Shot Espresso
        GameObject tripleShotEspresso = ObjectsRegistry.create("triple shot espresso");
        itemTextures[11] = tripleShotEspresso.getSprite().getTexture();
        itemNames[11] = "triple shot espresso";

// آیتم 12: Cookie
        GameObject cookie = ObjectsRegistry.create("cookie");
        itemTextures[12] = cookie.getSprite().getTexture();
        itemNames[12] = "cookie";

// آیتم 13: Hash Browns
        GameObject hashBrowns = ObjectsRegistry.create("hash browns");
        itemTextures[13] = hashBrowns.getSprite().getTexture();
        itemNames[13] = "hash browns";

// آیتم 14: Pancakes
        GameObject pancakes = ObjectsRegistry.create("pancakes");
        itemTextures[14] = pancakes.getSprite().getTexture();
        itemNames[14] = "pancakes";

// آیتم 15: Fruit Salad
        GameObject fruitSalad = ObjectsRegistry.create("fruit salad");
        itemTextures[15] = fruitSalad.getSprite().getTexture();
        itemNames[15] = "fruit salad";

// آیتم 16: Red Plate
        GameObject redPlate = ObjectsRegistry.create("red plate");
        itemTextures[16] = redPlate.getSprite().getTexture();
        itemNames[16] = "red plate";

// آیتم 17: Bread
        GameObject bread = ObjectsRegistry.create("bread");
        itemTextures[17] = bread.getSprite().getTexture();
        itemNames[17] = "bread";

// آیتم 18: Salmon Dinner
        GameObject salmonDinner = ObjectsRegistry.create("salmon dinner");
        itemTextures[18] = salmonDinner.getSprite().getTexture();
        itemNames[18] = "salmon dinner";

// آیتم 19: Vegetable Medley
        GameObject vegetableMedley = ObjectsRegistry.create("vegetable medley");
        itemTextures[19] = vegetableMedley.getSprite().getTexture();
        itemNames[19] = "vegetable medley";

// آیتم 20: Farmer's Lunch
        GameObject farmersLunch = ObjectsRegistry.create("farmer's lunch");
        itemTextures[20] = farmersLunch.getSprite().getTexture();
        itemNames[20] = "farmer's lunch";

// آیتم 21: Survival Burger
        GameObject survivalBurger = ObjectsRegistry.create("survival burger");
        itemTextures[21] = survivalBurger.getSprite().getTexture();
        itemNames[21] = "survival burger";

// آیتم 22: Dish O' The Sea
        GameObject dishOTheSea = ObjectsRegistry.create("dish o' the sea");
        itemTextures[22] = dishOTheSea.getSprite().getTexture();
        itemNames[22] = "dish o' the sea";

        for (int i = 0; i < 23; i++) {
            // ساخت ImageButton با تصویر آیتم
            ImageButton itemButton = createItemButton(itemTextures[i], itemNames[i]);

            // اضافه کردن کلیک‌لیسنر
            final int itemIndex = i;
            itemButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    System.out.println(itemIndex);
                    prepareFoodRecipe(itemNames[itemIndex]);

                }
            });

            currentTab.add(itemButton);

            // بعد از هر 3 آیتم، به خط جدید برو
            if ((i + 1) % 8 == 0) {
                currentTab.row();
            }
        }
    }


    private ImageButton createItemButton(Texture itemTexture, String itemName) {
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.imageUp = new TextureRegionDrawable(new TextureRegion(itemTexture));
        ImageButton button = new ImageButton(style);

        Optional<Recipe> recipeOpt = Recipe.getByName(itemName);
        String infoText = recipeOpt.map(Recipe::getInfo)
            .orElse("No information available");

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
        /*if (player.getInventory().getDaraiy().size() >=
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
        }*/

        showErrorDialog("You don't have the recipe for " + itemName + "!");
    }

    public void prepareFoodRecipe(String recipeName) {
        if (player.getInventory().getDaraiy().size() >=
            player.getInventory().getType().getSize()) {
            showErrorDialog("You have no space in your inventory!");
            return;
        }
        for (Recipe recipe : player.getGainedCookingRecipes()) {

            if (recipe.getResult().equals(recipeName)) {
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    if (!player.getInventory().hasItem(ingredientName, requiredQuantity)) {
                        showErrorDialog("You don't have enough " + ingredientName + "!");
                        return;
                    }
                }
                int energy = player.getEnergy();
                if (energy < 3 || player.getTurnEnergy() + 3 > 50) {
                    showErrorDialog("Not enough energy! use next turn");
                    return;
                }
                for (Map.Entry<String, Integer> ingredient : recipe.getIngredients().entrySet()) {
                    String ingredientName = ingredient.getKey();
                    int requiredQuantity = ingredient.getValue();
                    player.getInventory().removeFromInventory(ingredientName, requiredQuantity);
                }
                if (!player.getInventory().addToInventory(recipe.getResult(), 1)) {
                    showErrorDialog("Inventory is full!");
                    return;
                }
                player.increaseEnergy(-3);
                showErrorDialog("You successfully prepared " + recipe.getResult() + "!");
                return;
            }
        }

        showErrorDialog("You Don't have the recipe for " + recipeName + "!");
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

