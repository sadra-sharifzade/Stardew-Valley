package com.stardewValley.client.views;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.stardewValley.models.Player;
import com.stardewValley.models.Result;
import com.stardewValley.models.buildings.Shop;

import static com.stardewValley.client.views.GameView.hudStage;
import static com.stardewValley.client.views.GameView.pauseGame;

public class PurchaseWindow extends Window {
    private int quantity = 0;
    private final Label qtyLabel;
    private final TextButton minusBtn;
    private final TextButton plusBtn;
    private final TextButton buyBtn;
    private final TextButton cancelBtn;

    /**
     * @param itemName نام آیتمی که قرار است خریده شود
     * @param skin     اسکین UI
     */
    public PurchaseWindow(String itemName, Skin skin, int number, Shop shop, Player player) {
        super("Buy: " + itemName, skin);

        // 1) تنظیمات پنجره
        setModal(false);        // اجازه می‌ده سایر ورودی‌ها هم دریافت شوند
        setMovable(true);
        setResizable(false);
        pad(10);
        defaults().pad(5);

        // 2) Label نمایش تعداد
        qtyLabel = new Label(String.valueOf(quantity), skin);
        qtyLabel.setColor(Color.WHITE);
        qtyLabel.setFontScale(2);

        // 3) دکمه منفی
        minusBtn = new TextButton("-", skin);
        minusBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (quantity > 0) {
                    quantity--;
                    qtyLabel.setText(String.valueOf(quantity));
                    buyBtn.setDisabled(quantity == 0);
                }
            }
        });

        // 4) دکمه مثبت
        plusBtn = new TextButton("+", skin);
        plusBtn.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                quantity++;
                if (quantity > number) {
                    quantity = number;
                }
                qtyLabel.setText(String.valueOf(quantity));
                buyBtn.setDisabled(quantity == 0);
            }
        });

        // 5) دکمه کنسل
        cancelBtn = new TextButton("Cancel", skin);
        cancelBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                PurchaseWindow.this.remove();

            }
        });

        // 6) دکمه Buy
        buyBtn = new TextButton("Buy", skin);
        buyBtn.setDisabled(true); // تا qty>0 نباشد غیرفعال
        buyBtn.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                Result res = shop.purchase(player ,itemName, quantity);
                showErrorDialog(res.getMessage(), skin);
                PurchaseWindow.this.remove();
            }
        });

        // ===== چینش کامپوننت‌ها در جدول پنجره =====

        // ردیف دکمه‌های - 0 +
        Table counterTable = new Table();
        counterTable.add(minusBtn).width(50).height(50);
        counterTable.add(qtyLabel).width(60).height(50).padLeft(10).padRight(10);
        counterTable.add(plusBtn).width(50).height(50);

        // اضافه کردن به پنجره
        add(counterTable).colspan(2).row();
        add(cancelBtn).width(150).padTop(20);
        add(buyBtn).width(100).padTop(20);
    }

    /** مرکز صفحه کردن پنجره */
    public void centerWindow() {
        setPosition(
            (getStage().getWidth() - getWidth()) / 2,
            (getStage().getHeight() - getHeight()) / 2
        );
    }

    private void showErrorDialog(String message, Skin skin) {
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
