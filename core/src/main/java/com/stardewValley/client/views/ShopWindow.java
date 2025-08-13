package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.models.ObjectsRegistry;
import com.stardewValley.models.Recipe;
import com.stardewValley.models.buildings.Shop;
import com.stardewValley.models.Player;
import com.stardewValley.models.Result;

import java.util.Map;

import static com.stardewValley.client.views.GameView.hudStage;

public class ShopWindow extends Window {
    private final Player player;
    private final Shop shop;
    private final Skin skin;
    private Table currentTab;

    public ShopWindow(Player player, Shop shop, Skin skin) {
        super(shop.getName(), skin);
        this.player = player;
        this.shop   = shop;
        this.skin   = skin;

        setupWindow();
        createTabButtons();
        createContentArea();
        createCloseButton();
    }

    private void setupWindow() {
        setModal(false);             // غیر مودال چون می‌خوای B کلید پنجره رو ببنده
        setMovable(true);
        setResizable(false);
        setSize(1000,800);
        pad(10);
        defaults().pad(5);
    }

    private void createTabButtons() {
        Table tabBar = new Table();

        TextButton allBtn = new TextButton("All Products", skin);
        TextButton availBtn = new TextButton("Available Only", skin);

        allBtn.addListener(createTabListener(this::showAllTab));
        availBtn.addListener(createTabListener(this::showAvailableTab));

        tabBar.add(allBtn).width(400);
        tabBar.add(availBtn).width(500);

        add(tabBar).colspan(2).row();
    }

    private ChangeListener createTabListener(Runnable action) {
        return new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                currentTab.clear();
                action.run();
            }
        };
    }

    private void createContentArea() {
        currentTab = new Table();
        ScrollPane scroll = new ScrollPane(currentTab, skin);
        scroll.setFadeScrollBars(false);
        add(scroll).colspan(2).expand().fill().row();
    }

    private void createCloseButton() {
        TextButton close = new TextButton("Close", skin);
        close.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                setVisible(false);
            }
        });
        add(close).colspan(2).padTop(10);
    }

    /** Tab 1: همهٔ محصولات */
    private void showAllTab() {
        for (Map.Entry<String, Integer> entry : shop.getProducts().entrySet()) {
            String name  = entry.getKey();
            int    stock = entry.getValue();
            addProductItem(name, stock);
        }
        for(Recipe recipe : shop.getRecipes()) {
            String name  = recipe.getResult();
            int    stock = 1;
            addProductItem(name, stock);
        }
    }

    /** Tab 2: فقط کالاهای موجود (stock > 0) */
    private void showAvailableTab() {
        for (Map.Entry<String, Integer> entry : shop.getProducts().entrySet()) {
            String name  = entry.getKey();
            int    stock = entry.getValue();
            if (stock > 0) addProductItem(name, stock);
        }
        for(Recipe recipe : shop.getRecipes()) {
            String name  = recipe.getResult();
            addProductItem(name, 1);
        }
    }

    /**
     * یک ردیف نمایش محصول:
     * - آیکون محصول
     * - نام و موجودی
     * - دکمه خرید
     * - اگر stock == 0 باشد، کمرنگ می‌شود
     */
    private void addProductItem(String productName, int stock) {
        Table row = new Table();
        // 1) آیکون
        Texture t = ObjectsRegistry.create(productName).getSprite().getTexture();
        Image icon = new Image(new TextureRegionDrawable(new TextureRegion(t)));
        row.add(icon).size(40).padRight(10);

        // 2) نام و موجودی
        Label lbl = new Label(productName+" x "+stock, skin);
        if(stock > 200000) {
            lbl = new Label(productName+" x UNLIMITED", skin);
        }
        if (stock == 0) {
            lbl.setColor(1,1,1,0.4f); // کمرنگ اگر ناموجود
            icon.setColor(1,1,1,0.4f);
        }
        row.add(lbl).expandX().left();

        // 3) دکمه خرید
        TextButton buyBtn = new TextButton("Buy", skin);
        buyBtn.setDisabled(stock == 0);// غیرفعال اگر ناموجود
        buyBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                PurchaseWindow pw = new PurchaseWindow(productName, skin, stock, shop, player);
                hudStage.addActor(pw);
                pw.setSize(400, 300);
                pw.centerWindow();
                // بروزرسانی محتوا
                currentTab.clear();
                showAllTab();
            }
        });
        row.add(buyBtn).width(80).padLeft(10);

        currentTab.add(row).fillX().row();
    }

    /** برای مرکز کردن پنجره */
    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth())/2,
            (getStage().getHeight() - getHeight())/2
        );
    }

}
