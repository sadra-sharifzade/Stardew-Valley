package com.stardewValley.client.controllers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.stardewValley.client.GameAssetManager;
import com.stardewValley.client.GameClient;
import com.stardewValley.client.views.GameView;
import com.stardewValley.models.*;
import com.stardewValley.client.views.ShopWindow;
import com.stardewValley.models.Game;
import com.stardewValley.models.Player;
import com.stardewValley.models.buildings.Building;
import com.stardewValley.models.buildings.Farm;
import com.stardewValley.models.buildings.Greenhouse;

import java.util.HashMap;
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

                    if (shopWindow != null) {
                        shopWindow.remove(); // قبلی رو از Stage حذف کن
                        shopWindow = null;
                    }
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
        if (player.getFarm().getGreenhouse().getSprite().getBoundingRectangle().contains(x, y)) {
            return showGreenhouseBuildMenu();
        } else if (player.getFarm().getShippingBin().getSprite().getBoundingRectangle().contains(x, y)) {
            return showSellMenu();
        }
        return false;
    }

    private boolean showGreenhouseBuildMenu() {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window shopWindow = new Window("Building Greenhouse", skin);
        shopWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        shopWindow.setMovable(true);
        TextButton closeButton = new TextButton("Close", skin);
        TextButton buildButton = new TextButton("Build", skin);
        Table table = new Table();
        table.setFillParent(true);
        table.add(shopWindow);
        buildButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (player.getFarm().getGreenhouse().isFixed()) {
                    GameView.showNotif("You Have Built Greenhouse!");
                    return;
                }
                if (player.getMoney() < 1000) {
                    GameView.showNotif("You don't have enough money!");
                    return;
                }
                if (!player.getInventory().hasItem("wood", 500)) {
                    GameView.showNotif("You don't have enough wood!");
                    return;
                }
                player.setMoney(player.getMoney() - 1000);
                player.getInventory().removeFromInventory("wood", 500);
                Greenhouse greenhouse = player.getFarm().getGreenhouse();
                greenhouse.build();
                GameMap map = game.getGameMap();
                for (int i = 0; i < greenhouse.getHeight(); i++) {
                    for (int j = 1; j < greenhouse.getWidth() - 1; j++) {
                        if (i < greenhouse.getHeight() - 3)
                            map.setGround(greenhouse.getX() + j, greenhouse.getY() + i, Ground.PLOWED_SOIL);
                    }
                }
            }
        });
        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                shopWindow.remove();
                pauseGame = false;
                table.remove();
            }
        });
        shopWindow.add(new Label("You need 1000 money   Current money: "+ player.getMoney(), skin)).pad(10).row();
        shopWindow.add(new Label("You need 500 woods    Current amount: "+ player.getInventory().getQuantity("wood"), skin)).pad(10).row();
        shopWindow.add(closeButton).pad(10);
        shopWindow.add(buildButton).pad(10);
        hudStage.addActor(table);
        pauseGame = true;
        return true;
    }

    private boolean showSellMenu() {
        Skin skin = GameAssetManager.getInstance().getSkin();
        Window shopWindow = new Window("Sell Menu", skin);
        shopWindow.setPosition(Gdx.graphics.getWidth() / 2f, Gdx.graphics.getHeight() / 2f);
        shopWindow.setMovable(true);
        TextButton closeButton = new TextButton("Close", skin);
        Table table = new Table();
        table.setFillParent(true);
        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                shopWindow.remove();
                pauseGame = false;
                table.remove();
            }
        });
        Table inventoryTable = new Table();
        Table shippingBinTable = new Table();
        refreshShippingBin(inventoryTable, shippingBinTable);
        shopWindow.add(new SplitPane(new ScrollPane(inventoryTable,skin),new ScrollPane(shippingBinTable,skin),false,skin)).width(900).height(600).pad(10).row();
        shopWindow.add(closeButton).pad(10).row();
        table.add(shopWindow).width(1000);
        hudStage.addActor(table);
        pauseGame = true;
        return true;
    }
    private void refreshShippingBin(Table inventoryTable,Table shippingBinTable) {
        inventoryTable.clear();
        shippingBinTable.clear();
        Skin skin = GameAssetManager.getInstance().getSkin();
        inventoryTable.add(new Label("Inventory", skin)).pad(10).row();
        shippingBinTable.add(new Label("Shipping Bin", skin)).pad(10).row();
        for (GameObject item : player.getInventory().getDaraiy().keySet()) {
            int quantity = player.getInventory().getDaraiy().get(item);
            Table itemRow = new Table();
            Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
            itemRow.add(icon).size(40).padRight(10);

            itemRow.add(new Label(item.getName(), skin)).expandX().left().pad(10);
            itemRow.add(new Label("x" + quantity, skin)).expandX().right().pad(10);
            TextButton addToSellButton = new TextButton("+", skin);
            addToSellButton.setSize(20,20);
            addToSellButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (item.getSellPrice()==0){
                        GameView.showNotif("This Item is not Sellable!");
                        return;
                    }
                    player.getInventory().removeFromInventory(item.getName(), 1);
                    player.getFarm().getShippingBin().addToSales(item,1);
                    refreshShippingBin(inventoryTable, shippingBinTable);
                }
            });
            itemRow.add(addToSellButton).width(20).height(20);
            inventoryTable.add(itemRow).fillX().row();
        }
        HashMap<GameObject,Integer> sales =player.getFarm().getShippingBin().getSales();
        for (GameObject item : sales.keySet()) {
            int quantity = sales.get(item);
            Table itemRow = new Table();
            Image icon = new Image(new TextureRegionDrawable(new TextureRegion(item.getSprite().getTexture())));
            itemRow.add(icon).size(40).padRight(10);
            itemRow.add(new Label(item.getName(), skin)).expandX().left().pad(10);
            itemRow.add(new Label("x" + quantity, skin)).expandX().right().pad(10);
            TextButton backToInventoryButton = new TextButton("-", skin);
            backToInventoryButton.setSize(30,30);
            backToInventoryButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    player.getInventory().addToInventory(item.getName(), 1);
                    player.getFarm().getShippingBin().addToSales(item,-1);
                    refreshShippingBin(inventoryTable, shippingBinTable);
                }
            });
            itemRow.add(backToInventoryButton).width(30).height(30);
            shippingBinTable.add(itemRow).fillX().row();
        }
    }

    public void draw() {
        // رندر همه Buildingها در GameMap
        for (Building building : game.getGameMap().getBuildings()) {
            building.getSprite().draw(batch);
        }
        for (Farm farm:game.getGameMap().getFarms()){
            for (Building building:farm.getBuildings()){
                building.getSprite().draw(batch);
            }
            farm.getHome().getSprite().draw(batch);
        }
    }

    public void drawGreenhouses() {
        for (Farm farm:game.getGameMap().getFarms()){
            farm.getGreenhouse().getSprite().draw(batch);
    }}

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
