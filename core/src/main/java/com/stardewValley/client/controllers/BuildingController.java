package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.views.ShopWindow;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Shop;

import static com.stardewValley.client.views.GameView.batch;
import static com.stardewValley.client.views.GameView.hudStage;
import static com.stardewValley.client.views.GameView.pauseGame;

public class BuildingController {
    private final Game game;
    private final Player player;
    private ShopWindow shopWindow;

    public BuildingController(Game game, Player player) {
        this.game = game;
        this.player = player;
    }

    public void update(float delta) {
        // در این مثال چیزی برای آپدیتِ درون بازی لازم نیست
    }

    /**
     * وقتی روی صفحه کلیک می‌شود این متد فراخوانی شود.
     * اگر روی یک Shop کلیک شده باشد، ShopWindow باز می‌کند.
     */
    public boolean touched(float x, float y) {
        for (Building building : game.getGameMap().getBuildings()) {
            if (building.getSprite().getBoundingRectangle().contains(x, y)) {
                // اگر این ساختمان از نوع Shop است
                if (building instanceof Shop) {
                    Shop shop = (Shop) building;
                    // 1. پنجره خرید را می‌سازیم
                    shopWindow = new ShopWindow(player, shop, GameAssetManager.getInstance().getSkin());
                    // 2. وسط صفحه نمایشش می‌دهیم

                    // 3. به HUD Stage اضافه می‌کنیم
                    hudStage.addActor(shopWindow);
                    shopWindow.centerWindow();
                    // 4. بازی را متوقف می‌کنیم
                    return true;
                }
                // اگر ساختمان‌های دیگری داشتید می‌توانید اینجا مدیریت‌شان کنید...
            }
        }
        return false;
    }

    /**
     * ترسیم ساختمان‌ها در جهان بازی.
     * پنجرهٔ خرید خودکار در hudStage رندر می‌شود.
     */
    public void draw() {
        // رندر همه Buildingها در GameMap
        for (Building building : game.getGameMap().getBuildings()) {
            building.getSprite().draw(batch);
        }
    }

    /**
     * مدیریت کلیدها برای بستن ShopWindow با کلید B.
     * این متد را در keyDown صفحهٔ اصلی (GameView) فراخوانی کنید.
     */
    public boolean keyDown(int keycode) {
        if (keycode == Input.Keys.B && shopWindow != null && shopWindow.isVisible()) {
            shopWindow.setVisible(false);
            return true;
        }
        return false;
    }
}
