package com.stardewValley.client.views;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.models.GameObject;
import com.stardewValley.models.ObjectsRegistry;
import com.stardewValley.models.Player;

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
        setSize(800, 600);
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
        // TODO: اینجا textureهای آیتم‌ها را لود کنید (مثلاً از AssetManager)
        // آیتم 0: Cherry Bomb
        GameObject cherryBomb = ObjectsRegistry.create("cherry bomb");
        itemTextures[0] = cherryBomb.getSprite().getTexture();

// آیتم 1: Bomb
        GameObject bomb = ObjectsRegistry.create("bomb");
        itemTextures[1] = bomb.getSprite().getTexture();

// آیتم 2: Mega Bomb
        GameObject megaBomb = ObjectsRegistry.create("mega bomb");
        itemTextures[2] = megaBomb.getSprite().getTexture();

// آیتم 3: Sprinkler
        GameObject sprinkler = ObjectsRegistry.create("sprinkler");
        itemTextures[3] = sprinkler.getSprite().getTexture();

// آیتم 4: Quality Sprinkler
        GameObject qualitySprinkler = ObjectsRegistry.create("quality sprinkler");
        itemTextures[4] = qualitySprinkler.getSprite().getTexture();

// آیتم 5: Iridium Sprinkler
        GameObject iridiumSprinkler = ObjectsRegistry.create("iridium sprinkler");
        itemTextures[5] = iridiumSprinkler.getSprite().getTexture();

// آیتم 6: Charcoal Kiln
        GameObject charcoalKiln = ObjectsRegistry.create("charcoal kiln");
        itemTextures[6] = charcoalKiln.getSprite().getTexture();

// آیتم 7: Furnace
        GameObject furnace = ObjectsRegistry.create("furnace");
        itemTextures[7] = furnace.getSprite().getTexture();

// آیتم 8: Scarecrow
        GameObject scarecrow = ObjectsRegistry.create("scarecrow");
        itemTextures[8] = scarecrow.getSprite().getTexture();

// آیتم 9: Deluxe Scarecrow
        GameObject deluxeScarecrow = ObjectsRegistry.create("deluxe scarecrow");
        itemTextures[9] = deluxeScarecrow.getSprite().getTexture();

// آیتم 10: Bee House
        GameObject beeHouse = ObjectsRegistry.create("bee house");
        itemTextures[10] = beeHouse.getSprite().getTexture();

// آیتم 11: Cheese Press
        GameObject cheesePress = ObjectsRegistry.create("cheese press");
        itemTextures[11] = cheesePress.getSprite().getTexture();

// آیتم 12: Keg
        GameObject keg = ObjectsRegistry.create("keg");
        itemTextures[12] = keg.getSprite().getTexture();

// آیتم 13: Loom
        GameObject loom = ObjectsRegistry.create("loom");
        itemTextures[13] = loom.getSprite().getTexture();

// آیتم 14: Mayonnaise Machine
        GameObject mayoMachine = ObjectsRegistry.create("mayonnaise machine");
        itemTextures[14] = mayoMachine.getSprite().getTexture();

// آیتم 15: Oil Maker
        GameObject oilMaker = ObjectsRegistry.create("oil maker");
        itemTextures[15] = oilMaker.getSprite().getTexture();

// آیتم 16: Preserves Jar
        GameObject preservesJar = ObjectsRegistry.create("preserves jar");
        itemTextures[16] = preservesJar.getSprite().getTexture();

// آیتم 17: Dehydrator
        GameObject dehydrator = ObjectsRegistry.create("dehydrator");
        itemTextures[17] = dehydrator.getSprite().getTexture();

// آیتم 18: Grass Starter
        GameObject grassStarter = ObjectsRegistry.create("grass starter");
        itemTextures[18] = grassStarter.getSprite().getTexture();

// آیتم 19: Fish Smoker
        GameObject fishSmoker = ObjectsRegistry.create("fish smoker");
        itemTextures[19] = fishSmoker.getSprite().getTexture();

        for (int i = 0; i < 20; i++) {
            // ساخت ImageButton با تصویر آیتم
            ImageButton itemButton = createItemButton(itemTextures[i]);

            // اضافه کردن کلیک‌لیسنر
            final int itemIndex = i;
            itemButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    System.out.println(itemIndex);
                    // TODO: عملیات مورد نظر هنگام کلیک
                }
            });

            currentTab.add(itemButton);

            // بعد از هر 3 آیتم، به خط جدید برو
            if ((i + 1) % 7 == 0) {
                currentTab.row();
            }
        }
    }

    private ImageButton createItemButton(Texture itemTexture) {
        // ساخت استایل دکمه
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();

        // تصویر عادی
        style.imageUp = new TextureRegionDrawable(new TextureRegion(itemTexture));

        // تصویر هنگام hover (اختیاری - می‌توانید یک هایلایت یا border اضافه کنید)
        style.imageOver = new TextureRegionDrawable(new TextureRegion(itemTexture));
        //style.imageOver.getRegion().flip(false, true); // مثال: تغییر کوچک برای افکت hover

        // تصویر هنگام کلیک (اختیاری)
        style.imageDown = new TextureRegionDrawable(new TextureRegion(itemTexture));
        //style.imageDown.getRegion().setRegionWidth(itemTexture.getWidth() - 2); // مثال: کوچک کردن هنگام کلیک

        return new ImageButton(style);
    }
}
